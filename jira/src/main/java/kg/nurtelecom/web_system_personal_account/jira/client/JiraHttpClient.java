package kg.nurtelecom.web_system_personal_account.jira.client;

import kg.nurtelecom.web_system_personal_account.jira.adapter.JiraAdapter;
import kg.nurtelecom.web_system_personal_account.common.exception.jira.JiraHttpClientException;
import kg.nurtelecom.web_system_personal_account.jira.payload.request.JiraIssueBody;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueCreatedResponse;
import kg.nurtelecom.web_system_personal_account.jira.payload.response.JiraIssueGetResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;


@Slf4j
@Component
@RequiredArgsConstructor
public class JiraHttpClient implements JiraAdapter {

    private static final String ISSUE_PATH = "/rest/api/3/issue";

    private final RestClient jiraRestClient;


    @Override
    public JiraIssueCreatedResponse createIssue(JiraIssueBody body) {
        try {
            JiraIssueCreatedResponse response = jiraRestClient.post()
                    .uri(ISSUE_PATH)
                    .body(body)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new HttpClientErrorException(
                                res.getStatusCode(),
                                "Jira отклонил создание задачи: " + res.getStatusCode()
                        );
                    })
                    .body(JiraIssueCreatedResponse.class);

            if (response == null || response.key() == null || response.key().isBlank()) {
                throw new JiraHttpClientException("Jira вернул пустой ключ задачи", true);
            }

            log.info("Создана задача в Jira: key={}, id={}", response.key(), response.id());
            return response;

        } catch (JiraHttpClientException ex) {
            throw ex;
        } catch (HttpClientErrorException ex) {
            log.error("Jira 4xx при создании задачи: summary={}, status={}, body={}",
                    body.getFields().getSummary(), ex.getStatusCode(), ex.getResponseBodyAsString());
            throw new JiraHttpClientException(
                    "Jira 4xx error: " + ex.getStatusCode(), ex, true
            );
        } catch (RestClientException ex) {
            log.error("Jira временно недоступна при создании задачи: summary={}, error={}",
                    body.getFields().getSummary(), ex.getMessage());
            throw new JiraHttpClientException("Jira временно недоступна", ex, false);
        }
    }
}