package com.Saihitesh.ResumeAnalyzer.UserFolder;
import com.Saihitesh.ResumeAnalyzer.UserFolder.JwtSecurity.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserDto userDto) {
        Optional<User> isExists = userService.findByEmail(userDto.getEmail());

        Optional<User> isExitsUser=userService.findByName(userDto.getUsername());

        if (isExists.isPresent() || isExitsUser.isPresent()) {
            return ResponseEntity.status(400).body(
                    Map.of("message", "User with the given username or email already exists!")
            );
        }
        User user=new User();
        user.setUsername(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        User savedUser = userService.createUser(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) {

        Optional<User> user = userService
                .validateUser(loginRequest.getEmail(), loginRequest.getPassword());

        if (user.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        User u = user.get();
        String token = jwtUtil.generateToken(u.getUsername());

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "user", Map.of(
                                "id", u.getId(),
                                "username", u.getUsername(),
                                "email", u.getEmail()
                        )
                )
        );
    }


    @GetMapping("/{id}/resumes")
    public ResponseEntity<?> getUserWithResumes(@PathVariable Long id) {
        Map<String, Object> userData = userService.getUserWithResumes(id);
        return ResponseEntity.ok(userData);
    }


    @PutMapping("/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User user) {
        userService.updateUser(id, user);
        return ResponseEntity.ok("User updated successfully");
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }
    @GetMapping("/{id}/dashboard")
    public ResponseEntity<?> getUserDashboard(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserDashboard(id));
    }

    @GetMapping("/viewAllUsers")
    public ResponseEntity<List<User>> getAllUsers(){
        return ResponseEntity.ok().body(userService.getAllUsers());
    }

}
