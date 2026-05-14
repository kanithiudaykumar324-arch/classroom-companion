package com.sim.classroom_companion.bot;

import java.util.ArrayList;
import java.util.List;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import com.sim.classroom_companion.service.UserService;
import com.sim.classroom_companion.service.AssignmentService;
import com.sim.classroom_companion.entity.Assignment;
import java.util.List;
import com.sim.classroom_companion.ai.GeminiService;
import java.util.List;
import com.sim.classroom_companion.entity.User;

@Component
public class ClassroomBot extends TelegramLongPollingBot {

    @Value("${telegram.bot.username}")
    private String botUsername;

    @Value("${telegram.bot.token}")
    private String botToken;
    private final UserService userService;
    private final AssignmentService assignmentService;
    private final GeminiService geminiService;
    private final java.util.Map<Long, Boolean> assignmentMode = new java.util.HashMap<>();
    private final java.util.Map<Long, Boolean> aiMode =
            new java.util.HashMap<>();
    private final java.util.Map<Long, Boolean> addStudentMode =
            new java.util.HashMap<>();
    private final java.util.Map<Long, Boolean> homeworkMode =
            new java.util.HashMap<>();
    public ClassroomBot(UserService userService,
                        AssignmentService assignmentService,
                        GeminiService geminiService) {

        this.userService = userService;
        this.assignmentService = assignmentService;
        this.geminiService = geminiService;
    }
    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {

            String message = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            SendMessage sendMessage = new SendMessage();

            sendMessage.setChatId(chatId.toString());

            if (message.equalsIgnoreCase("/start")) {

                sendMessage.setText("Welcome to Classroom Companion Bot 🚀\nChoose your role:");

                ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();

                List<KeyboardRow> keyboard = new ArrayList<>();

                KeyboardRow row = new KeyboardRow();

                row.add("Teacher");
                row.add("Student");
                row.add("Help");

                keyboard.add(row);

                keyboardMarkup.setKeyboard(keyboard);

                keyboardMarkup.setResizeKeyboard(true);
                keyboardMarkup.setOneTimeKeyboard(false);
                keyboardMarkup.setSelective(true);

                sendMessage.setReplyMarkup(keyboardMarkup);
            } else if (message.equalsIgnoreCase("Teacher")) {

                userService.saveUser(
                        chatId,
                        update.getMessage().getFrom().getFirstName(),
                        "TEACHER"
                );

                sendMessage.setText("Welcome Teacher 👨‍🏫");
                ReplyKeyboardMarkup teacherKeyboard = new ReplyKeyboardMarkup();

                List<KeyboardRow> teacherRows = new ArrayList<>();

                KeyboardRow teacherRow = new KeyboardRow();

                teacherRow.add("Create Assignment");
                teacherRow.add("View Students");
                teacherRow.add("View Assignments");
                teacherRow.add("Add Student");

                teacherRows.add(teacherRow);

                teacherKeyboard.setKeyboard(teacherRows);

                teacherKeyboard.setResizeKeyboard(true);

                sendMessage.setReplyMarkup(teacherKeyboard);

            } else if (message.equalsIgnoreCase("Student")) {

                userService.saveUser(
                        chatId,
                        update.getMessage().getFrom().getFirstName(),
                        "STUDENT"
                );

                sendMessage.setText("Welcome Student 👨‍🎓");
                ReplyKeyboardMarkup studentKeyboard = new ReplyKeyboardMarkup();

                List<KeyboardRow> studentRows = new ArrayList<>();

                KeyboardRow studentRow = new KeyboardRow();

                studentRow.add("View Assignments");
                studentRow.add("Submit Homework");
                studentRow.add("Ask AI Tutor");

                studentRows.add(studentRow);

                studentKeyboard.setKeyboard(studentRows);

                studentKeyboard.setResizeKeyboard(true);

                sendMessage.setReplyMarkup(studentKeyboard);

            } else if (message.equalsIgnoreCase("Help")) {

                sendMessage.setText("Choose Teacher or Student role.");

            } else if (message.equalsIgnoreCase("Create Assignment")) {

                assignmentMode.put(chatId, true);

                sendMessage.setText("Please send assignment title.");

            } else if (assignmentMode.getOrDefault(chatId, false)) {

                try {

                    String[] parts =
                            message.split(",", 2);

                    String title =
                            parts[0].trim();

                    String deadline =
                            parts[1].trim();

                    assignmentService.saveAssignment(
                            title,
                            deadline
                    );

                    assignmentMode.put(chatId, false);

                    sendMessage.setText(
                            "Assignment saved successfully ✅"
                    );

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format:\n" +
                                    "Math Homework, 2026-05-20"
                    );
                }
            }else if (message.equalsIgnoreCase("View Students")) {

                List<User> students =
                        userService.getAllStudents();

                if (students.isEmpty()) {

                    sendMessage.setText(
                            "No students found."
                    );

                } else {

                    StringBuilder builder =
                            new StringBuilder();

                    builder.append("👨‍🎓 Students:\n\n");

                    for (User student : students) {

                        builder.append("• ")
                                .append(student.getUsername())
                                .append("\n");
                    }

                    sendMessage.setText(builder.toString());
                }
            }
            else if (message.equalsIgnoreCase("View Assignments")) {

                List<Assignment> assignments =
                        assignmentService.getAllAssignments();

                if (assignments.isEmpty()) {

                    sendMessage.setText(
                            "No assignments found."
                    );

                } else {

                    StringBuilder builder =
                            new StringBuilder();

                    builder.append("📚 Assignments:\n\n");

                    for (Assignment assignment : assignments) {

                        builder.append(assignment.getId())
                                .append(". ")
                                .append(assignment.getTitle())
                                .append(" — ")
                                .append(assignment.getStatus())
                                .append(" — Deadline: ")
                                .append(assignment.getDeadline())
                                .append("\n");
                    }

                    sendMessage.setText(builder.toString());
                }
            }
            else if (message.toLowerCase().startsWith("complete ")) {

                try {

                    Long assignmentId = Long.parseLong(
                            message.split(" ")[1]
                    );

                    boolean updated =
                            assignmentService.completeAssignment(
                                    assignmentId
                            );

                    if (updated) {

                        sendMessage.setText(
                                "Assignment marked as COMPLETED ✅"
                        );

                    } else {

                        sendMessage.setText(
                                "Assignment not found."
                        );
                    }

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format: complete 1"
                    );
                }
            }else if (message.toLowerCase().startsWith("feedback ")) {

                try {

                    String[] parts = message.split(" ", 3);

                    Long assignmentId =
                            Long.parseLong(parts[1]);

                    String feedbackText = parts[2];

                    boolean updated =
                            assignmentService.addFeedback(
                                    assignmentId,
                                    feedbackText
                            );

                    if (updated) {

                        sendMessage.setText(
                                "Feedback added successfully ✅"
                        );

                    } else {

                        sendMessage.setText(
                                "Assignment not found."
                        );
                    }

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format: feedback 1 Good work"
                    );
                }

            }
            else if (message.toLowerCase().startsWith("pending ")) {

                try {

                    Long assignmentId = Long.parseLong(
                            message.split(" ")[1]
                    );

                    boolean updated =
                            assignmentService.markPending(
                                    assignmentId
                            );

                    if (updated) {

                        sendMessage.setText(
                                "Assignment marked as PENDING 🔄"
                        );

                    } else {

                        sendMessage.setText(
                                "Assignment not found."
                        );
                    }

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format: pending 4"
                    );
                }

            }else if (message.equalsIgnoreCase("Ask AI Tutor")) {

                aiMode.put(chatId, true);

                sendMessage.setText(
                        "Ask your question to AI Tutor 🤖"
                );

            }else if (aiMode.getOrDefault(chatId, false)) {

                String aiReply =
                        geminiService.askGemini(message);

                sendMessage.setText(aiReply);

                aiMode.put(chatId, false);

            }
            else if (message.toLowerCase().startsWith("progress ")) {

                try {

                    String[] parts =
                            message.split(" ", 3);

                    Long assignmentId =
                            Long.parseLong(parts[1]);

                    String statusText =
                            parts[2];

                    boolean updated =
                            assignmentService.updateStatus(
                                    assignmentId,
                                    statusText
                            );

                    if (updated) {

                        sendMessage.setText(
                                "Progress updated successfully ✅"
                        );

                    } else {

                        sendMessage.setText(
                                "Assignment not found."
                        );
                    }

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format: progress 1 done 2 paragraphs"
                    );
                }
            }
            else if (message.equalsIgnoreCase("Submit Homework")) {

                homeworkMode.put(chatId, true);

                sendMessage.setText(
                        "Enter the status of the homework."
                );
            }
            else if (homeworkMode.getOrDefault(chatId, false)) {

                try {

                    String[] parts = message.split(" ");

                    Long assignmentId =
                            Long.parseLong(
                                    parts[parts.length - 1]
                            );

                    String statusText =
                            message.substring(
                                    0,
                                    message.lastIndexOf(" ")
                            );

                    boolean updated =
                            assignmentService.updateStatus(
                                    assignmentId,
                                    statusText
                            );

                    if (updated) {

                        sendMessage.setText(
                                "Homework status updated ✅"
                        );

                    } else {

                        sendMessage.setText(
                                "Assignment not found."
                        );
                    }

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format:\n" +
                                    "Completed 4"
                    );
                }

                homeworkMode.put(chatId, false);
            }
            else if (message.toLowerCase().startsWith("addstudent ")) {

                try {

                    String username =
                            message.substring(11);

                    userService.addStudent(username);

                    sendMessage.setText(
                            "Student onboarded successfully ✅"
                    );

                } catch (Exception e) {

                    sendMessage.setText(
                            "Use format: addstudent Rahul"
                    );
                }
            }
            else if (message.equalsIgnoreCase("Add Student")) {

                addStudentMode.put(chatId, true);

                sendMessage.setText(
                        "Enter student name:"
                );
            }
            else if (addStudentMode.getOrDefault(chatId, false)) {

                userService.addStudent(message);

                sendMessage.setText(
                        "Student onboarded successfully ✅"
                );

                addStudentMode.put(chatId, false);
            }
            else {

            sendMessage.setText("Invalid option");

        }

            try {
                execute(sendMessage);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }
    }
}
