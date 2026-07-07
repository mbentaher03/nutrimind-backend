package com.nutrimind.service;

import com.nutrimind.dto.MoodRequest;
import com.nutrimind.entity.MoodLog;
import com.nutrimind.entity.User;
import com.nutrimind.repository.MoodRepository;
import com.nutrimind.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MoodService {

    @Autowired
    private MoodRepository moodRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public MoodLog logMood(Long userId, MoodRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        MoodLog mood = new MoodLog();
        mood.setUser(user);
        mood.setMoodType(request.getMoodType());
        mood.setNotes(request.getNotes());
        mood.setIntensity(request.getIntensity());

        MoodLog savedMood = moodRepository.save(mood);

        // Check if the mood is STRESSED and send a WebSocket notification
        if (savedMood.getMoodType() == MoodLog.MoodType.STRESSED) {
            String notification = "Wellness Alert: We noticed you are feeling Stressed. Take a deep breath and consider a short break!";
            messagingTemplate.convertAndSend("/topic/notifications/" + userId, notification);
        }

        return savedMood;
    }

    public List<MoodLog> getMoodsByUser(Long userId) {
        return moodRepository.findByUserIdOrderByLoggedAtDesc(userId);
    }

    public void deleteMood(Long id) {
        moodRepository.deleteById(id);
    }
}