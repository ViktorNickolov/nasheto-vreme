package com.nashetovreme.shared.timeline;

import com.nashetovreme.moment.Moment;
import com.nashetovreme.moment.MomentRepository;
import com.nashetovreme.emotion.EmotionEntry;
import com.nashetovreme.emotion.EmotionRepository;
import com.nashetovreme.question.QuestionAnswer;
import com.nashetovreme.question.QuestionAnswerRepository;
import com.nashetovreme.security.AuthenticatedUser;
import com.nashetovreme.shared.audit.AuditEventLogger;
import com.nashetovreme.shared.timeline.dto.TimelineItemResponse;
import com.nashetovreme.together.TogetherActivity;
import com.nashetovreme.together.TogetherActivityRepository;
import com.nashetovreme.user.User;
import com.nashetovreme.user.UserRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class TimelineService {

    private static final String TYPE_ALL = "ALL";
    private static final String TYPE_MOMENT = "MOMENT";
    private static final String TYPE_ANSWER = "ANSWER";
    private static final String TYPE_EMOTION = "EMOTION";
    private static final String TYPE_TOGETHER_ACTIVITY = "TOGETHER_ACTIVITY";

    private final MomentRepository momentRepository;
    private final QuestionAnswerRepository questionAnswerRepository;
    private final EmotionRepository emotionRepository;
    private final TogetherActivityRepository togetherActivityRepository;
    private final AuditEventLogger auditEventLogger;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<TimelineItemResponse> getTimeline(Long familyId,
                                                  String type,
                                                  int limit,
                                                  AuthenticatedUser principal) {
        Long resolvedFamilyId = familyId != null ? familyId : principal.getFamilyId();
        if (resolvedFamilyId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Family id is required");
        }

        verifyFamilyAccess(resolvedFamilyId, principal);

        List<TimelineItemResponse> items = new ArrayList<>();

        String normalizedType = normalizeRequestedType(type);

        if (shouldIncludeType(normalizedType, TYPE_MOMENT)) {
            List<Moment> moments = momentRepository.findByFamilyIdOrderByCreatedAtDesc(resolvedFamilyId);
            Map<Long, User> usersById = userRepository.findAllById(moments.stream()
                            .map(Moment::getCreatedByUserId)
                            .filter(id -> id != null)
                            .distinct()
                            .toList())
                    .stream()
                    .collect(java.util.stream.Collectors.toMap(User::getId, Function.identity()));
            moments.forEach(moment -> items.add(new TimelineItemResponse(
                    TYPE_MOMENT,
                    moment.getId(),
                    moment.getTitle(),
                    moment.getDescription(),
                    moment.getImageUrl(),
                    moment.getCreatedByUserId(),
                    resolveAuthorName(usersById.get(moment.getCreatedByUserId())),
                    moment.getCreatedAt()
            )));
        }

        if (shouldIncludeType(normalizedType, TYPE_ANSWER)) {
            List<QuestionAnswer> answers = questionAnswerRepository.findByFamilyIdOrderByCreatedAtDesc(resolvedFamilyId);
            answers.forEach(answer -> items.add(new TimelineItemResponse(
                    TYPE_ANSWER,
                    answer.getId(),
                    answer.getQuestion().getTitle(),
                    answer.getAnswerText(),
                    null,
                    answer.getAuthor().getId(),
                    answer.getAuthor().getFirstName() + " " + answer.getAuthor().getLastName(),
                    answer.getCreatedAt()
            )));
        }

        if (shouldIncludeType(normalizedType, TYPE_EMOTION)) {
            List<EmotionEntry> emotions = emotionRepository.findByFamilyIdOrderByCreatedAtDesc(resolvedFamilyId);
            emotions.forEach(emotion -> items.add(new TimelineItemResponse(
                    TYPE_EMOTION,
                    emotion.getId(),
                    emotion.getEmotionType(),
                    resolveEmotionDetails(emotion),
                    null,
                    emotion.getAuthor() == null ? null : emotion.getAuthor().getId(),
                    resolveAuthorName(emotion.getAuthor()),
                    emotion.getCreatedAt()
            )));
        }

        if (shouldIncludeType(normalizedType, TYPE_TOGETHER_ACTIVITY)) {
            List<TogetherActivity> activities = togetherActivityRepository.findByFamilyIdOrderByCreatedAtDesc(resolvedFamilyId);
            Map<Long, User> usersById = userRepository.findAllById(activities.stream()
                            .map(TogetherActivity::getCreatedByUserId)
                            .filter(id -> id != null)
                            .distinct()
                            .toList())
                    .stream()
                    .collect(java.util.stream.Collectors.toMap(User::getId, Function.identity()));

            activities.forEach(activity -> items.add(new TimelineItemResponse(
                    TYPE_TOGETHER_ACTIVITY,
                    activity.getId(),
                    activity.getTitle(),
                    activity.getDescription(),
                    null,
                    activity.getCreatedByUserId(),
                    resolveAuthorName(usersById.get(activity.getCreatedByUserId())),
                    activity.getCreatedAt()
            )));
        }

        return items.stream()
                .sorted(Comparator.comparing(TimelineItemResponse::createdAt).reversed())
                .limit(Math.max(limit, 1))
                .toList();
    }

    private void verifyFamilyAccess(Long requestedFamilyId, AuthenticatedUser principal) {
        if (principal.getFamilyId() == null || !principal.getFamilyId().equals(requestedFamilyId)) {
            auditEventLogger.familyAccessDenied(
                    "timeline",
                    principal.getId(),
                    principal.getFamilyId(),
                    requestedFamilyId
            );
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied for this family");
        }
    }

    private static String resolveAuthorName(User user) {
        if (user == null) {
            return null;
        }
        return (user.getFirstName() + " " + user.getLastName()).trim();
    }

    private static String normalizeRequestedType(String type) {
        String normalized = type == null ? TYPE_ALL : type.trim().toUpperCase();
        if (TYPE_MOMENT.equals(normalized)
                || TYPE_ANSWER.equals(normalized)
                || TYPE_EMOTION.equals(normalized)
                || TYPE_TOGETHER_ACTIVITY.equals(normalized)
                || TYPE_ALL.equals(normalized)) {
            return normalized;
        }
        return TYPE_ALL;
    }

    private static boolean shouldIncludeType(String requestedType, String itemType) {
        return TYPE_ALL.equals(requestedType) || itemType.equals(requestedType);
    }

    private static String resolveEmotionDetails(EmotionEntry emotion) {
        if (emotion == null) {
            return null;
        }
        if (emotion.getHappenedNote() != null && !emotion.getHappenedNote().isBlank()) {
            return emotion.getHappenedNote();
        }
        if (emotion.getHelpedNote() != null && !emotion.getHelpedNote().isBlank()) {
            return emotion.getHelpedNote();
        }
        if (emotion.getNeedsNote() != null && !emotion.getNeedsNote().isBlank()) {
            return emotion.getNeedsNote();
        }
        return null;
    }
}

