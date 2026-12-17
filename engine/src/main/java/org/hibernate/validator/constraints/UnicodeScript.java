package org.hibernate.validator.constraints;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import org.hibernate.validator.Incubating;
import org.hibernate.validator.constraints.UnicodeScript.List;

/**
 * Validates that every character of the annotated character sequence belongs to one of the specified
 * {@link java.lang.Character.UnicodeScript Unicode scripts}.
 * <p>
 * Characters of the scripts {@link java.lang.Character.UnicodeScript#COMMON COMMON} (e.g. digits, whitespace,
 * most punctuation, emoji) and {@link java.lang.Character.UnicodeScript#INHERITED INHERITED} (e.g. combining accents)
 * are shared by several scripts and are always allowed. For example, {@code @UnicodeScript(LATIN)} accepts
 * {@code "José 2"} and {@code "123"}, but rejects any value containing a Cyrillic or a Greek letter.
 * <p>
 * Scripts are determined by code point with {@link java.lang.Character.UnicodeScript#of(int)}, and therefore depend
 * on the version of Unicode supported by the JDK in use. As a consequence, this constraint may produce different
 * results for the same text on different JDK versions, e.g. a character added in a more recent version of Unicode
 * is unassigned, and thus {@code UNKNOWN}, on a JDK that does not support that version.
 * <p>
 * Also note that:
 * <ul>
 * <li>unassigned and private use code points, as well as unpaired surrogates, belong to the script
 * {@link java.lang.Character.UnicodeScript#UNKNOWN UNKNOWN} and are rejected unless it is explicitly specified;</li>
 * <li>the {@code Script_Extensions} Unicode property is not taken into account;</li>
 * <li>no Unicode normalization is applied.</li>
 * </ul>
 * <p>
 * This constraint is not a protection against spoofing: when several scripts are specified, they can be freely mixed,
 * including their visually similar characters. Invisible characters, such as the zero-width space or the
 * bidirectional controls, are {@code COMMON} or {@code INHERITED} and therefore always allowed.
 * <p>
 * {@code null} values and empty character sequences are considered valid.
 *
 * @author Andrea Boriero
 * @see <a href="https://www.unicode.org/reports/tr24/">Unicode Standard Annex #24: Unicode Script Property</a>
 * @since 10.0
 */
@Documented
@Constraint(validatedBy = { })
@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
@Retention(RUNTIME)
@Repeatable(List.class)
@Incubating
public @interface UnicodeScript {

	/**
	 * @return the allowed Unicode scripts, in addition to {@code COMMON} and {@code INHERITED}.
	 * At least one script must be specified.
	 */
	Character.UnicodeScript[] value();

	String message() default "{org.hibernate.validator.constraints.UnicodeScript.message}";

	Class<?>[] groups() default { };

	Class<? extends Payload>[] payload() default { };

	/**
	 * Defines several {@code @UnicodeScript} annotations on the same element.
	 */
	@Target({ METHOD, FIELD, ANNOTATION_TYPE, CONSTRUCTOR, PARAMETER, TYPE_USE })
	@Retention(RUNTIME)
	@Documented
	public @interface List {
		UnicodeScript[] value();
	}
}
