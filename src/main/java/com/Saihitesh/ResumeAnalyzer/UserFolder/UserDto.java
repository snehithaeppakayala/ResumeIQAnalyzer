package com.Saihitesh.ResumeAnalyzer.UserFolder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@AllArgsConstructor
@Getter
@Setter
public class UserDto {

    private String username;
    private String email;
    private String password;
}
