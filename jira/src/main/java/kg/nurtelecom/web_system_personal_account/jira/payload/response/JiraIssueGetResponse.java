package kg.nurtelecom.web_system_personal_account.jira.payload.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.stream.Collectors;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraIssueGetResponse(
        String id,
        String key,
        Fields fields
) {

    public String statusName() {
        if (fields == null || fields.status() == null) {
            return null;
        }

        return fields.status().name();
    }

    public String customRating() {
        if (fields == null || fields.customfield_10040() == null) {
            return null;
        }
        return fields.customfield_10040().value();
    }

    public String latestCommentText() {
        if (fields == null || fields.comment() == null) {
            return null;
        }

        List<CommentItem> comments = fields.comment().comments();

        if (comments == null || comments.isEmpty()) {
            return null;
        }

        CommentItem last = comments.get(comments.size() - 1);

        if (last.body() == null || last.body().content() == null) {
            return null;
        }

        return last.body().content().stream()
                .filter(block -> block.content() != null)
                .flatMap(block -> block.content().stream())
                .filter(node -> "text".equals(node.type()) && node.text() != null)
                .map(TextNode::text)
                .collect(Collectors.joining(" "));
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Fields(
            Status status,
            Comment comment,
            CustomFieldOption customfield_10039,
            CustomFieldOption customfield_10040
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CustomFieldOption(
            String id,
            String value
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Status(String name) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Comment(List<CommentItem> comments) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommentItem(CommentBody body) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CommentBody(
            String type,
            Integer version,
            List<ContentBlock> content
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ContentBlock(
            String type,
            List<TextNode> content
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TextNode(
            String type,
            String text
    ) {}
}