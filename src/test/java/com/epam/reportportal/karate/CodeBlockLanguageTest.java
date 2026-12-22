/*
 * Copyright 2026 EPAM Systems
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.reportportal.karate;

import io.karatelabs.gherkin.Step;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class CodeBlockLanguageTest {

	@Test
	public void test_markdown_code_without_language() {
		assertThat(ReportPortalUtils.asMarkdownCode("{ a: 1 }"), equalTo("```\n{ a: 1 }\n```"));
		assertThat(ReportPortalUtils.asMarkdownCode(null, "{ a: 1 }"), equalTo("```\n{ a: 1 }\n```"));
		assertThat(ReportPortalUtils.asMarkdownCode(" ", "{ a: 1 }"), equalTo("```\n{ a: 1 }\n```"));
	}

	@Test
	public void test_markdown_code_with_language() {
		assertThat(ReportPortalUtils.asMarkdownCode("javascript", "{ a: 1 }"), equalTo("```javascript\n{ a: 1 }\n```"));
		assertThat(ReportPortalUtils.asMarkdownCode("xml", "<a>1</a>"), equalTo("```xml\n<a>1</a>\n```"));
	}

	public static Stream<Arguments> docStrings() {
		return Stream.of(
				Arguments.of(null, "{\n  username: 'user'\n}", "javascript"),
				Arguments.of("request", "{\n  username: 'user'\n}", "javascript"),
				Arguments.of("request", "{ \"username\": \"user\" }", "javascript"),
				Arguments.of("match", "  [1, 2, 3]", "javascript"),
				Arguments.of("def", "function(x) {\n  return x + 1;\n}", "javascript"),
				Arguments.of("def", "function myFun (x) { return x; }", "javascript"),
				Arguments.of("eval", "karate.log('hello')", "javascript"),
				Arguments.of("request", "<user><name>user</name></user>", "xml"),
				Arguments.of("xml", "\n<user/>", "xml"),
				Arguments.of("yaml", "name: user\nroles:\n  - admin", "yaml"),
				Arguments.of("text", "{ username: 'user' }", null),
				Arguments.of("csv", "name,role\nuser,admin", null),
				Arguments.of("def", "functional test", null),
				Arguments.of("request", "plain text", null),
				Arguments.of("def", "$response.items[0]", null),
				Arguments.of("request", " ", null),
				Arguments.of("request", null, null)
		);
	}

	@ParameterizedTest
	@MethodSource("docStrings")
	public void test_docstring_language(String keyword, String docString, String expectedLanguage) {
		Step step = mock(Step.class);
		when(step.getKeyword()).thenReturn(keyword);
		when(step.getDocString()).thenReturn(docString);
		assertThat(ReportPortalUtils.getDocStringLanguage(step), equalTo(expectedLanguage));
	}
}
