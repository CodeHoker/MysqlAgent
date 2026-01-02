package org.example.mysqlagent;

import okhttp3.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

@SpringBootTest
class MysqlAgentApplicationTests {

	@Test
	void contextLoads() throws IOException {

		OkHttpClient client = new OkHttpClient().newBuilder()
				.build();
		MediaType mediaType = MediaType.parse("text/event-stream");
		RequestBody body = RequestBody.create(mediaType, "");
		Request request = new Request.Builder()
				.url("http://localhost:8080/api/assistant/chat?chatId=123&userMessage=帮我检查一下当前数据库中有多少表")
				.method("POST", body)
				.addHeader("Authorization", "Basic dXNlcjoxMjM0NTY=")
				.addHeader("Cookie", "JSESSIONID=40C39628D881B4032862253D016EF54A; JSESSIONID=40C39628D881B4032862253D016EF54A")
				.addHeader("Content-Type", "text/event-stream")
				.build();
		Response response = client.newCall(request).execute();
		System.out.println(response.body().toString());
	}

}
