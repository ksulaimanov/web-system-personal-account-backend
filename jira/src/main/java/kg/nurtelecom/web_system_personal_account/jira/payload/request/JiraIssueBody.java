package kg.nurtelecom.web_system_personal_account.jira.payload.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JiraIssueBody {

    private Fields fields;

    @Data
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Fields {
        private Project project;
        private String summary;
        private Description description;
        private IssueType issuetype;

        private Priority priority;

        private CustomFieldOption customfield_10039;
        private CustomFieldOption customfield_10040;
    }

    @Data
    @Builder
    public static class Project {
        private String key;
    }

    @Data
    @Builder
    public static class IssueType {
        private String id;
    }

    @Data
    @Builder
    public static class Priority {
        private String id;
    }

    @Data
    @Builder
    public static class CustomFieldOption {
        private String value;
    }

    @Data
    @Builder
    public static class Description {
        private String type;
        private int version;
        private List<Content> content;
    }

    @Data
    @Builder
    public static class Content {
        private String type;
        private List<Text> content;
    }

    @Data
    @Builder
    public static class Text {
        private String type;
        private String text;
    }
}