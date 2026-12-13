package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.SearchHistoryMessage;
import com.company.smartprocedure.model.SearchHistory;

import java.util.List;

public interface SearchHistoryRepository {

    String createConversation(String agentEmail);

    void addMessage(String conversationId, String role, String content);

    List<SearchHistoryMessage> history(String conversationId);

    List<SearchHistory> listByAgent(String agentEmail);

    void saveFeedback(String conversationId, String agentEmail, boolean useful, String comment);
}
