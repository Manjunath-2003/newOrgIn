package com.spaisingtech.authservice.service.external;

import com.spaisingtech.authservice.dto.CreateUserProfileRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = "user-service")
public interface UserService{

    @PostMapping("/internal/user-profile")
    void createProfile(@RequestBody CreateUserProfileRequest request);

}
