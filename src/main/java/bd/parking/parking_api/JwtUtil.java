package bd.parking.parking_api;

import java.util.Date;

import java.security.Key;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

   private static  final Key key= Keys.secretKeyFor(SignatureAlgorithm.HS256);
    private final long EXPIRATION= 1000*60*60;

    public String generateToken(String userName){
return Jwts.builder().setSubject(userName).setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis()+EXPIRATION)).signWith(key).compact();
    }
    public String extractUser(String token){
return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validToken(String token){
try{
        Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
        return true;
    }
catch(JwtException e){
    return false;
}
}



  
    }

    

