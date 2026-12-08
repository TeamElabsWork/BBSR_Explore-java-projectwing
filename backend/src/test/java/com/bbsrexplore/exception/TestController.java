package com.bbsrexplore.exception;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test/not-found")
    public void notFound() {
        throw new ResourceNotFoundException("Place not found with id: 999");
    }

    @GetMapping("/test/server-error")
    public void serverError() {
        throw new IllegalStateException("Simulated internal error");
    }

    @PostMapping("/test/validate")
    public String validate(@Valid @RequestBody TestRequest request) {
        return "Valid request";
    }

    public static class TestRequest {

        @NotBlank(message = "Name cannot be blank")
        private String name;

        public TestRequest() {
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
