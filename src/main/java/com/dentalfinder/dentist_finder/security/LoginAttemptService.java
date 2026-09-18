package com.dentalfinder.dentist_finder.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {

    private final Map<String, Integer>attempts=new ConcurrentHashMap<>();
    private final Map<String,Instant>lockoutUntil=new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS=7;
    private static final Duration LOCKOUT_TIME=Duration.ofMinutes(15);

    public void checkNotLocked(String email){
        Instant lockedUntil=lockoutUntil.get(email);
        if(lockedUntil!=null && Instant.now().isBefore(lockedUntil)){
            throw new IllegalArgumentException("Too many attempts try later");
        }
    }
    public void recordFailure(String email){
        int count=attempts.merge(email,1,Integer::sum);
        if(count>=MAX_ATTEMPTS){
            lockoutUntil.put(email,Instant.now().plus(LOCKOUT_TIME));
            attempts.remove(email);
        }
    }
    public void recordSuccess(String email){
        attempts.remove(email);
        lockoutUntil.remove(email);
    }
}
