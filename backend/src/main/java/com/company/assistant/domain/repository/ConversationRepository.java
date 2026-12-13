package com.company.assistant.domain.repository;

import com.company.assistant.domain.model.ConversationMessage;
import com.company.assistant.domain.model.ConversationSummary;

import java.util.List;

public interface ConversationRepository {

    String createConversation(String agentEmail);

    void addMessage(String conversationId, String role, String content);

    List<ConversationMessage> history(String conversationId);

    List<ConversationSummary> listByAgent(String agentEmail);

    void saveFeedback(String conversationId, String agentEmail, boolean useful, String comment);
}
