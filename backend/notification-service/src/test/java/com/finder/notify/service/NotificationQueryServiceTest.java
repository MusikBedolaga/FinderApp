package com.finder.notify.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.finder.notify.domain.NotificationEntity;
import com.finder.notify.repo.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

@ExtendWith(MockitoExtension.class)
class NotificationQueryServiceTest {

    @Mock
    private NotificationRepository repository;

    @InjectMocks
    private NotificationQueryService service;

    @Test
    void markRead_saves() {
        var uid = UUID.randomUUID();
        var nid = UUID.randomUUID();
        var n = new NotificationEntity();
        n.setId(nid);
        n.setUserId(uid);
        n.setRead(false);
        when(repository.findById(nid)).thenReturn(Optional.of(n));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        service.markRead(uid, nid);
        assertThat(n.isRead()).isTrue();
        verify(repository).save(n);
    }

    @Test
    void my_mapsTitleBody() {
        var uid = UUID.randomUUID();
        var n = new NotificationEntity();
        n.setId(UUID.randomUUID());
        n.setUserId(uid);
        n.setType("X");
        n.setTitle("T");
        n.setBody("B");
        n.setRead(false);
        when(repository.findByUserIdOrderByCreatedAtDesc(any(UUID.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(n)));
        var out = service.my(uid, 10);
        assertThat(out).hasSize(1);
        assertThat(out.get(0).getTitle()).isEqualTo("T");
        assertThat(out.get(0).getBody()).isEqualTo("B");
    }
}
