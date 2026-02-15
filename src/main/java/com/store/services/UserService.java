package com.store.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import com.store.entity.User;
import com.store.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class UserService implements UserDetailsService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public String signin(String username, String password) {
    	//Find user in DB
        User user = userRepository.findByUsername(username);
        
        //Compare:	Raw password (user typed) and Encrypted password (stored)
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
        	//Create JWT
        	return generateToken(user);
        } else {
            return null;
        }
    }

    public void signup(String username, String password) {
        if (userRepository.findByUsername(username) != null) {
        	
            throw new RuntimeException("Username already exists");
        }
        //Encrypt password and save as a new user 
        User user = new User(username, passwordEncoder.encode(password));
        //Save to DB
        userRepository.save(user);
    }

    
    // jwt Structure :-
    //HEADER   → algorithm (HS256)
    //PAYLOAD  → username, issue time, expire
    //SIGNATURE→ secret key
    
    // IMPORTANT: Yeh key kam se kam 32 characters ki honi chahiye
    private static final String SECRET_STRING = "ye-meri-bohot-lambi-aur-secure-secret-key-hai-123456";
    
    //This converts string → cryptographic key
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    //This is where JWT is created.
    //JWT = Username + Time + Expiry + (Secret → Sealed Token)
    public String generateToken(User user) {
        return Jwts.builder()								//Starts JWT creation process
                .setSubject(user.getUsername())				//Stores who this token belongs to
                .setIssuedAt(new Date())					//Sets when token was created
                .setExpiration(new Date(System.currentTimeMillis() + 86400000)) // After 1 day → token becomes invalid
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256)
                //Adds security signature
                //SECRET_KEY → your private secret
                //HS256 → hashing algorithm
                //HS256 = HMAC + SHA-256
                //HS256 works like this:
                //1️⃣ Take JWT data (Header + Payload)
                //2️⃣ Combine it with the secret key
                //3️⃣ Run a hashing process (HMAC-SHA256)
                //4️⃣ Produce a signature
                //5️⃣ Attach the signature to the token
                //now final jwt is this -> Header.Payload.Signature
                //Without HS256: Anyone could: Change username inside JWT ,Change expiry time, Pretend to be another user
                //With HS256: ✅ Any change breaks the signature ,✅ Server immediately rejects the token
                
                .compact();							//Converts everything into final token string
    }

    
    //It checks if the JWT is valid and then extracts the username from it.
    //“Check token → trust token → read username”
    //The parser is the machine that opens this text, checks it, and reads data from it.
    public String getUsernameFromToken(String token) {
        return Jwts.parserBuilder()					//Starts a JWT reader/validator -- “Let me prepare a machine that can read JWT safely.”
                .setSigningKey(SECRET_KEY)			//Gives the secret key to the parser 
                .build()						//Finalizes the parser
                								//“Okay, I now have everything I need. Lock the setup.”
                								//After build(): Parser is ready , Configuration cannot change
                .parseClaimsJws(token)			//This does ALL security checks: 
                								//Splits token into parts
                								//Recreates signature using secret key
                								//Compares signatures , Checks expiry
                //✔ Valid → returns payload
                //❌ Invalid → throws error
                .getBody()						//Gets the payload part of JWT
                .getSubject();					//Reads the username (sub) from payload
    }

    
    //Spring Security calls this method to load user information when it wants to authenticate or authorize a user.
    @Override
    //“I am implementing a method required by an interface.”
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }
        return new UserDetailsImpl(user);				// UserDetailsImpl = A wrapper that converts your User into Spring Security’s language.
    }
}
