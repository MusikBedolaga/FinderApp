package com.finder.admin.service;

import java.util.List;
import java.util.stream.Collectors;

import com.finder.admin.dto.BlockedMessageView;
import com.finder.admin.dto.ComplaintMvpView;
import com.finder.admin.moderation.BlockedMessageRepository;
import com.finder.admin.moderation.ComplaintMvpRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModerationService {

    private final BlockedMessageRepository blockedMessageRepository;
    private final ComplaintMvpRepository complaintMvpRepository;

    public ModerationService(
            BlockedMessageRepository blockedMessageRepository, ComplaintMvpRepository complaintMvpRepository) {
        this.blockedMessageRepository = blockedMessageRepository;
        this.complaintMvpRepository = complaintMvpRepository;
    }

    @Transactional(readOnly = true)
    public List<BlockedMessageView> listBlockedMessages() {
        return blockedMessageRepository.findByOrderByCreatedAtDesc().stream()
                .map(e -> new BlockedMessageView(
                        e.getId(), e.getChatId(), e.getSenderId(), e.getScore(), e.getPreview(), e.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComplaintMvpView> listComplaintsMvp() {
        return complaintMvpRepository.findByOrderByCreatedAtDesc().stream()
                .map(e -> new ComplaintMvpView(
                        e.getId(),
                        e.getReporterId(),
                        e.getTargetUserId(),
                        e.getReason(),
                        e.getDetails(),
                        e.getStatus(),
                        e.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }
}
