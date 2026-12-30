package org.hibernate.validator.test.internal.xml.exception;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import jakarta.validation.Configuration;
import jakarta.validation.ValidationException;

import org.hibernate.validator.testutil.TestForIssue;
import org.hibernate.validator.testutils.ValidatorUtil;

import org.junit.jupiter.api.Test;

/**
 * @author Hardy Ferentschik
 */
public class XmlConfigurationExceptionTest {

	@Test
	@TestForIssue(jiraKey = "HV-620")
	public void testMissingAnnotationAttribute() {
		final Configuration<?> configuration = ValidatorUtil.getConfiguration();
		configuration.addMapping( XmlConfigurationExceptionTest.class.getResourceAsStream( "hv-620-mapping.xml" ) );

		assertThatThrownBy( () -> configuration.buildValidatorFactory() )
				.isInstanceOf( ValidationException.class )
				.satisfies( e -> {
					assertTrue( e.getMessage().startsWith( "HV000012" ) );
					Throwable cause = e.getCause();
					assertEquals(
							"HV000085: No value provided for attribute 'regexp' of annotation @jakarta.validation.constraints.Pattern.",
							cause.getMessage(),
							"Wrong error message"
					);
				} );
	}

	@Test
	@TestForIssue(jiraKey = "HV-2344")
	public void testUnknownEnumConstant() {
		final Configuration<?> configuration = ValidatorUtil.getConfiguration();
		configuration.addMapping( mapping(
				"jakarta.validation.constraints.Pattern",
				"<element name=\"regexp\">y</element><element name=\"flags\">CASE_INSENSITVE</element>"
		) );

		assertThatThrownBy( () -> configuration.buildValidatorFactory() )
				.isInstanceOf( ValidationException.class )
				.hasMessageStartingWith( "HV000293" )
				.hasMessageContaining( "CASE_INSENSITVE" );
	}

	@Test
	@TestForIssue(jiraKey = "HV-2344")
	public void testPlainValueForAnnotationParameter() {
		final Configuration<?> configuration = ValidatorUtil.getConfiguration();
		configuration.addMapping( mapping( "jakarta.validation.constraints.Pattern$List", "<element name=\"value\">abc</element>" ) );

		assertThatThrownBy( () -> configuration.buildValidatorFactory() )
				.isInstanceOf( ValidationException.class )
				.hasMessageStartingWith( "HV000112" );
	}

	private static InputStream mapping(String annotation, String elements) {
		String xml = "<constraint-mappings xmlns=\"https://jakarta.ee/xml/ns/validation/mapping\" version=\"3.0\">"
				+ "<bean class=\"" + Foo.class.getName() + "\"><field name=\"value\">"
				+ "<constraint annotation=\"" + annotation + "\">" + elements + "</constraint>"
				+ "</field></bean></constraint-mappings>";
		return new ByteArrayInputStream( xml.getBytes( StandardCharsets.UTF_8 ) );
	}

	private static class Foo {
		@SuppressWarnings("unused")
		private String value;
	}
}
