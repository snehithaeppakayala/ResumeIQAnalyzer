package com.Saihitesh.ResumeAnalyzer.UserFolder;

import com.Saihitesh.ResumeAnalyzer.ResumeFolder.Resume;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public User createUser(User user) {
        if (user.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if(user.getUsername()==null){
            throw new RuntimeException("Username is Required");
        }
        if(user.getEmail()==null){
            throw new RuntimeException("Email is Required");
        }
        return userRepository.save(user);
    }


    public Optional<User> validateUser(String email, String rawPassword) {
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent()) {
            String storedHashedPassword = user.get().getPassword();

            if (passwordEncoder.matches(rawPassword, storedHashedPassword)) {
                return user;
            }
        }
        return Optional.empty();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public void updateUser(Long id, User updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updatedUser.getUsername() != null) user.setUsername(updatedUser.getUsername());
        if (updatedUser.getEmail() != null) user.setEmail(updatedUser.getEmail());
        if (updatedUser.getPassword() != null)
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));

        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user=userRepository.findById(id)
                        .orElseThrow(()-> new RuntimeException("User with id:"+id+" does not exists"));
        userRepository.deleteById(id);
    }

    public Map<String, Object> getUserWithResumes(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("resumes", user.getResumes());
        return data;
    }

    public Map<String, Object> getUserDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("user", user);
        dashboard.put("totalResumes", user.getResumes().size());
        dashboard.put("latestResume", user.getResumes().stream()
                .max(Comparator.comparing(Resume::getUploadedAt))
                .orElse(null));
        return dashboard;
    }

    public Optional<User> findByEmail(String email){
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByName(String name){
        return userRepository.findByUsername(name);
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }
}
