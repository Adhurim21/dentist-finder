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

    private static final int Max_Attempts=7;
    private static final Duration Lockout_Time=Duration.ofMinutes(15);

    public void checkNotLocked(String email){
        Instant lockedUntil=lockoutUntil.get(email);
        if(lockedUntil!=null && Instant.now().isBefore(lockedUntil)){
            throw new IllegalArgumentException("Too many attempts try later");
        }
    }
    public void recordFailure(String email){
        int count=attempts.merge(email,1,Integer::sum);
        if(count>=Max_Attempts){
            lockoutUntil.put(email,Instant.now().plus(Lockout_Time));
            attempts.remove(email);
        }
    }
    public void recordSuccess(String email){
        attempts.remove(email);
        lockoutUntil.remove(email);
    }
}
