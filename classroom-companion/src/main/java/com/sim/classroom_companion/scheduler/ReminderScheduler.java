package com.sim.classroom_companion.scheduler;

import com.sim.classroom_companion.entity.Assignment;
import com.sim.classroom_companion.repository.AssignmentRepository;
import com.sim.classroom_companion.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.bots.AbsSender;

import java.util.List;

@Component
public class ReminderScheduler {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final AbsSender bot;

    public ReminderScheduler(
            AssignmentRepository assignmentRepository,
            UserRepository userRepository,
            AbsSender bot
    ) {
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.bot = bot;
    }

    @Scheduled(fixedRate = 60000)
    public void sendReminders() {

        List<Assignment> pendingAssignments =
                assignmentRepository.findAll()
                        .stream()
                        .filter(a ->
                                "PENDING".equals(a.getStatus()))
                        .toList();

        if (pendingAssignments.isEmpty()) {
            return;
        }

        userRepository.findAll().forEach(user -> {

            try {

                SendMessage message =
                        new SendMessage();

                message.setChatId(
                        user.getTelegramId()
                );

                message.setText(
                        "Reminder 🔔\n" +
                                "You have pending assignments."
                );

                bot.execute(message);

            } catch (Exception e) {

                e.printStackTrace();
            }

        });

        System.out.println(
                "Reminder sent successfully"
        );
    }
}
