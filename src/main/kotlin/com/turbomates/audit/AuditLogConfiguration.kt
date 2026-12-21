package com.turbomates.audit

import io.ktor.server.application.ApplicationCall

/**
 * Configuration for the AuditLog plugin
 */
class AuditLogConfiguration {
    /**
     * Storage implementation to use for storing audit log entries
     */
    var storage: AuditLogStorage<*> = InMemoryAuditLogStorage()

    /**
     * Whether to include request headers in the audit log
     */
    var includeHeaders: Boolean = true

    /**
     * Whether to include query parameters in the audit log
     */
    var includeQueryParameters: Boolean = true

    /**
     * Whether to include request body in the audit log for POST requests
     */
    var includeRequestBody: Boolean = true

    /**
     * Set of header names to exclude from logging (case-insensitive)
     */
    var excludedHeaders: Set<String> = setOf("authorization", "cookie", "set-cookie")

    /**
     * Set of paths to exclude from audit logging (exact match)
     */
    var excludedPaths: Set<String> = setOf("/health", "/metrics")

    /**
     * Function to modify the audit log entry before storing
     */
    var modifyEntry: (AuditLogEntry, ApplicationCall) -> AuditLogEntry = { entry, _ -> entry }

    /**
     * Function to extract principal information from the call
     * Returns an AuditLogPrincipal or null if not applicable
     */
    var principal: (io.ktor.server.application.ApplicationCall) -> AuditLogPrincipal? = { null }

    /**
     * Whether to audit only the requests for which [principal] returns a value.
     * Applies to routes marked with `audit()` too. The body of a skipped request is not read.
     */
    var requirePrincipal: Boolean = false

    /**
     * Function to extract application-specific metadata from the call.
     * Called while the call is being responded to, so the principal and call attributes are available.
     */
    var metadata: (ApplicationCall) -> Map<String, String> = { emptyMap() }

    /**
     * Function to determine if a request should be audited
     * Returns true if the request should be audited, false otherwise
     */
    var shouldAudit: (method: String, path: String) -> Boolean = { method, path ->
        !excludedPaths.contains(path)
    }

    /**
     * Function to filter headers before logging
     * Returns a map of headers that should be included in the audit log
     */
    var headerFilter: (Map<String, List<String>>) -> Map<String, List<String>> = { headers ->
        if (includeHeaders) {
            headers.filterKeys { key ->
                !excludedHeaders.contains(key.lowercase())
            }
        } else {
            emptyMap()
        }
    }
}
