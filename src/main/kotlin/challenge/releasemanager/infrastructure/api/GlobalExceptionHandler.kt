package challenge.releasemanager.infrastructure.api

import challenge.releasemanager.application.SystemVersionNotFoundException
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
internal class GlobalExceptionHandler {

    @ExceptionHandler(SystemVersionNotFoundException::class)
    fun handleResourceNotFound(ex: SystemVersionNotFoundException): ResponseEntity<String> {
        return ResponseEntity.status(404).body("""{"message": "SystemVersion ${ex.systemVersion} not found."}""")
    }
}
