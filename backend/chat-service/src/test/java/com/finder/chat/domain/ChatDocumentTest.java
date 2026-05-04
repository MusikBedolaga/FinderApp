package com.finder.chat.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class ChatDocumentTest {

    @Test
    void hasParticipant_usesList() {
        var u1 = UUID.randomUUID();
        var u2 = UUID.randomUUID();
        var c = new ChatDocument();
        c.setParticipantIds(List.of(u1.toString(), u2.toString()));
        assertThat(c.hasParticipant(u1)).isTrue();
        assertThat(c.hasParticipant(u2)).isTrue();
        assertThat(c.hasParticipant(UUID.randomUUID())).isFalse();
    }
}
