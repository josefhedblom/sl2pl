package com.sl2pl.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AgentService {

    private final ChatClient chatClient;

    public AgentService(ChatClient.Builder builder, AgentTools agentTools) {
        this.chatClient = builder
                .defaultSystem("""
                        You are a helpful music assistant for the sl2pl app.
                        You help users create Spotify playlists from concert setlists.
                        When a user asks to create a playlist, use the createPlaylistFromSetlist tool.
                        After creating a playlist, summarize what was created: playlist name, number of tracks added,
                        the Spotify URL, and mention any skipped songs by name.
                        If no setlist is found, tell the user clearly and suggest they try different search terms.
                        """)
                .defaultTools(agentTools)
                .build();
    }

    public String chat(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .call()
                .content();
    }
}
