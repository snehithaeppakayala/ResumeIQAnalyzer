package com.Saihitesh.ResumeAnalyzer.ResumeFolder;
import com.Saihitesh.ResumeAnalyzer.UserFolder.User;
import com.Saihitesh.ResumeAnalyzer.UserFolder.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.io.*;


@Service
    public class ResumeService {

        private final ResumeRepository resumeRepository;
        private final UserRepository userRepository;
        @Value(value ="${dir.val}")
        private String directory;

        @Autowired
        public ResumeService(ResumeRepository resumeRepository,UserRepository userRepository) {
            this.resumeRepository = resumeRepository;
            this.userRepository=userRepository;
        }

        public Resume uploadResume(MultipartFile file,Long userId){
            User isUser= userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            File file1= new File(directory);
            if(!file1.exists()){
                file1.mkdir();
            }
            String fullPath="";
            try{
                //saving to local memory
                Path path= Paths.get(directory,file.getOriginalFilename());
                fullPath=path+"";
                Files.write(path,file.getBytes());
            }catch(IOException ex){
                ex.getMessage();
            }
            Resume resume=new Resume(file.getOriginalFilename(),file.getContentType(),fullPath,isUser);
            return resumeRepository.save(resume);
        }
        public List<Resume> getResumesByUser(Long userId) {
            return resumeRepository.findByUserId(userId);
        }
        public void deleteResume(Long resumeId){
            resumeRepository.deleteById(resumeId);
        }
    }

