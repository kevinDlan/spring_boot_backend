package com.kotlin_backend_app.sprint_boot_backend.security

import com.kotlin_backend_app.sprint_boot_backend.common.Constant
import io.jsonwebtoken.ExpiredJwtException
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter (
    private val jwtService: JwtService
): OncePerRequestFilter()
{
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
       try {

           val path = request.requestURI

           if (Constant.excludedPaths.any { path.startsWith(it) }) {
               filterChain.doFilter(request, response)
               return
           }

           val authHeader = request.getHeader("Authorization")

           if(authHeader != null && authHeader.startsWith("Bearer "))
           {
               if(jwtService.validateAccessToken(authHeader))
               {
                   val userId = jwtService.getUserIdFromToken(authHeader)
                   val auth = UsernamePasswordAuthenticationToken(userId, null, emptyList())
                   SecurityContextHolder.getContext().authentication = auth
               }
           }

           filterChain.doFilter(request, response)
       } catch (e: ExpiredJwtException) {

           response.status = HttpStatus.UNAUTHORIZED.value()
           response.contentType = "application/json"
           response.writer.write("""
               |{
               |"success":false,
               |"error": "Token expired", 
               |"message": "Your session has expired. Please login again."
               |}""".trimMargin())
       } catch (e: Exception) {

           response.status = HttpStatus.UNAUTHORIZED.value()
           response.contentType = "application/json"
           response.writer.write("""{"success":false,"error": "Invalid token", "message": "${e.localizedMessage}"}""")
       }
    }
}