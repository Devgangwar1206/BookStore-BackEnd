package com.store.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.store.services.UserService;

import java.io.IOException;


//This filter checks every incoming request, finds JWT, verifies it, and tells Spring Security: “Yes, this user is authenticated.”
//Browser Request
//		↓
//JwtAuthenticationFilter
//		↓
//Spring Security Context
//		↓
//	Controller


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {	//Run this filter once per request (not twice, not more)

	private UserService userService;

	@Autowired
	public void setUserService(UserService userService) {
	    this.userService = userService;
	}

    //This method runs for EVERY HTTP request and decides whether 
    //the user is authenticated or not using JWT.
    @Override
    protected void doFilterInternal(
    		HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException
    { 

        String jwt = getJwtFromRequest(request);	//getJwtFromRequest this method giving us only token of jwt without bearer

        if (jwt != null) {
        	
            String username = null;
            
            try {
            	
                System.out.println("Validating JWT: " + jwt);
                username = userService.getUsernameFromToken(jwt);		
                			//internally in the getUsernameFromToken : JWT is:
                			//Verified using secret key
                			//Checked for tampering
                			//Checked for expiry
                System.out.println("Username from token: " + username);
                
            } catch (Exception e) {
                System.out.println("JWT Validation Failed: " + e.getMessage());
                e.printStackTrace();
            }

            //If the JWT is valid and the user is not logged in (valid token is present) yet, then log the user in.
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                //SecurityContextHolder :- 	A place where Spring Security stores login information.
            	//getContext :-	Get the security memory for the current request cause of
            	//	Each request has its own security context.
            	//getAuthentication :-	Get the login information stored for this request.
            	//	If user is logged in, this object exists, If not, it is null.
            	
            	var userDetails = userService.loadUserByUsername(username);			
            	//LOAD USER FROM DATABASE
            	
            	//now we created An authenticated user object with his roles named as authToken
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                //UsernamePasswordAuthenticationToken this have 3 parameters 
                //1.userDetails - The authenticated user’s full information ,Username ,Password (encrypted) , Roles/authorities
                //2.null - Password is not needed cause of User already proved identity via JWT
                //3.userDetails.getAuthorities() - The roles/permissions of the user.
                
                //this line attaches request information to the login token.
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                SecurityContextHolder.getContext().setAuthentication(authToken);
                //Stores user identity in memory
                //Marks user as authenticated
                //Allows access to protected endpoints
            }
        }

        filterChain.doFilter(request, response);
        //“I’m done with my work — now pass the request to the next filter or controller.”
        //Browser
        //	↓
        //Filter 1
        //  ↓
        //Filter 2
        //	 ↓
        //JwtAuthenticationFilter  ← (your filter)
        //	  ↓
        //Spring Security Filters
        //	  ↓
        // Controller			//All filters together are called the FilterChain.
        //doFilter :-	Send this request forward in the chain.
    }

    
    //This method tries to find the JWT token inside the incoming request.
    //jwt can came from in two types cause of Different frontends send JWT differently
    //Some send via Authorization header and Some store it in cookies
    private String getJwtFromRequest(HttpServletRequest request) {
    	
        // 1. Pehle Header check karein
        String bearerToken = request.getHeader("Authorization");
        //Reads the HTTP header named Authorization ex:- Authorization: Bearer eyJhbGciOiJIUzI1Ni...
        
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7); // Sirf token bhejien cause of jwt sends us this:- Bearer <token>
        }

        // 2. Phir Cookie check karein
        if (request.getCookies() != null) {			//“Does this request have cookies?”
            
        	for (var cookie : request.getCookies()) {		//“Check each cookie one by one”
                
        		if ("token".equals(cookie.getName())) {		//“Is this cookie named ‘token’?”
                    return cookie.getValue(); // Cookie mein "Bearer" nahi hota, direct value hoti hai
                }
            }
        }
        return null;
    }
}

