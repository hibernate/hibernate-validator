package org.hibernate.validator.ap.internal.util;

/**
 * Contains the fully-qualified names of types used by the annotation processor
 * which are accessed only via the mirror API in order to avoid references to
 * the actual class objects.
 *
 * @author Gunnar Morling
 */
public class TypeNames {

	public static class BeanValidationTypes {

		public static final String JAVAX_VALIDATION = "jakarta.validation";

		public static final String CONSTRAINT = JAVAX_VALIDATION + ".Constraint";
		public static final String CONSTRAINT_TARGET = JAVAX_VALIDATION + ".ConstraintTarget";
		public static final String CONSTRAINT_VALIDATOR = JAVAX_VALIDATION + ".ConstraintValidator";
		public static final String GROUP_SEQUENCE = JAVAX_VALIDATION + ".GroupSequence";
		public static final String PAYLOAD = JAVAX_VALIDATION + ".Payload";
		public static final String VALID = JAVAX_VALIDATION + ".Valid";

		public static final String JAVAX_VALIDATION_CONSTRAINTS = "jakarta.validation.constraints";

		public static final String ASSERT_FALSE = JAVAX_VALIDATION_CONSTRAINTS + ".AssertFalse";
		public static final String ASSERT_TRUE = JAVAX_VALIDATION_CONSTRAINTS + ".AssertTrue";
		public static final String DECIMAL_MAX = JAVAX_VALIDATION_CONSTRAINTS + ".DecimalMax";
		public static final String DECIMAL_MIN = JAVAX_VALIDATION_CONSTRAINTS + ".DecimalMin";
		public static final String DIGITS = JAVAX_VALIDATION_CONSTRAINTS + ".Digits";
		public static final String EMAIL = JAVAX_VALIDATION_CONSTRAINTS + ".Email";
		public static final String FUTURE = JAVAX_VALIDATION_CONSTRAINTS + ".Future";
		public static final String FUTURE_OR_PRESENT = JAVAX_VALIDATION_CONSTRAINTS + ".FutureOrPresent";
		public static final String MAX = JAVAX_VALIDATION_CONSTRAINTS + ".Max";
		public static final String MIN = JAVAX_VALIDATION_CONSTRAINTS + ".Min";
		public static final String NEGATIVE = JAVAX_VALIDATION_CONSTRAINTS + ".Negative";
		public static final String NEGATIVE_OR_ZERO = JAVAX_VALIDATION_CONSTRAINTS + ".NegativeOrZero";
		public static final String NOT_BLANK = JAVAX_VALIDATION_CONSTRAINTS + ".NotBlank";
		public static final String NOT_EMPTY = JAVAX_VALIDATION_CONSTRAINTS + ".NotEmpty";
		public static final String NOT_NULL = JAVAX_VALIDATION_CONSTRAINTS + ".NotNull";
		public static final String NULL = JAVAX_VALIDATION_CONSTRAINTS + ".Null";
		public static final String PAST = JAVAX_VALIDATION_CONSTRAINTS + ".Past";
		public static final String PAST_OR_PRESENT = JAVAX_VALIDATION_CONSTRAINTS + ".PastOrPresent";
		public static final String PATTERN = JAVAX_VALIDATION_CONSTRAINTS + ".Pattern";
		public static final String POSITIVE = JAVAX_VALIDATION_CONSTRAINTS + ".Positive";
		public static final String POSITIVE_OR_ZERO = JAVAX_VALIDATION_CONSTRAINTS + ".PositiveOrZero";
		public static final String SIZE = JAVAX_VALIDATION_CONSTRAINTS + ".Size";

		public static final String CONSTRAINTVALIDATION = "jakarta.validation.constraintvalidation";

		public static final String SUPPORTED_VALIDATION_TARGET = CONSTRAINTVALIDATION + ".SupportedValidationTarget";
	}

	public static class HibernateValidatorTypes {

		private static final String ORG_HIBERNATE_VALIDATOR_GROUP = "org.hibernate.validator.group";
		public static final String GROUP_SEQUENCE_PROVIDER = ORG_HIBERNATE_VALIDATOR_GROUP + ".GroupSequenceProvider";

		private static final String ORG_HIBERNATE_VALIDATOR_SPI_GROUP = "org.hibernate.validator.spi.group";
		public static final String DEFAULT_GROUP_SEQUENCE_PROVIDER = ORG_HIBERNATE_VALIDATOR_SPI_GROUP + ".DefaultGroupSequenceProvider";

		private static final String ORG_HIBERNATE_VALIDATOR_CONSTRAINTS = "org.hibernate.validator.constraints";

		public static final String BIC = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".BIC";
		public static final String BITCOIN_ADDRESS = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".BitcoinAddress";

		public static final String CODE_POINT_LENGTH = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".CodePointLength";
		public static final String CONTAINS = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Contains";
		public static final String CREDIT_CARD_NUMBER = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".CreditCardNumber";
		public static final String CURRENCY = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Currency";
		public static final String DATE_TIME_FORMAT = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".DateTimeFormat";
		public static final String EAN = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".EAN";
		public static final String EMAIL = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Email";
		public static final String ENCODING = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Encoding";
		public static final String ENDS_WITH = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".EndsWith";
		public static final String FINITE = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Finite";
		public static final String HEXADEIMAL = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Hexadecimal";
		public static final String IBAN = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".IBAN";
		public static final String IP_ADDRESS = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".IpAddress";
		public static final String ISBN = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ISBN";
		public static final String ISSN = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ISSN";
		public static final String LENGTH = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Length";
		public static final String MOD_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ModCheck";
		public static final String LUHN_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".LuhnCheck";
		public static final String MOD_10_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Mod10Check";
		public static final String MOD_11_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Mod11Check";
		public static final String CUIL_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ar.CUIL";
		public static final String CUIT_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ar.CUIT";
		public static final String TITULO_ELEITORAL_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".br.TituloEleitoral";
		public static final String RANGE = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Range";
		public static final String RENAVAM_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".br.RENAVAM";
		public static final String CPF_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".br.CPF";
		public static final String CNPJ_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".br.CNPJ";
		public static final String REGON_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".pl.REGON";
		public static final String NIP_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".pl.NIP";
		public static final String PESEL_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".pl.PESEL";
		public static final String RUC_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".py.RUC";
		public static final String INN_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ru.INN";
		public static final String CODICE_FISCALE_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".it.CodiceFiscale";
		public static final String PARTITA_IVA_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".it.PartitaIVA";
		public static final String KOR_RRN_CHECK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".kor.KorRRN";
		public static final String PASSWORD_POLICY = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".PasswordPolicy";
		public static final String PASSWORD_STRENGTH = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".PasswordStrength";
		public static final String PORT = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Port";
		public static final String NO_HIDDEN_CHARACTERS = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NoHiddenCharacters";
		public static final String NOT_COMPROMISED = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NotCompromised";
		public static final String NORMALIZED = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Normalized";
		public static final String NULL_OR_NOT_BLANK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NullOrNotBlank";
		public static final String NULL_OR_NOT_EMPTY = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NullOrNotEmpty";
		public static final String UUID = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".UUID";
		public static final String NOT_BLANK = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NotBlank";
		public static final String NOT_EMPTY = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".NotEmpty";
		public static final String SCRIPT_ASSERT = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".ScriptAssert";
		public static final String STARTS_WITH = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".StartsWith";
		public static final String TRIMMED = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Trimmed";
		public static final String UNIQUE_ELEMENTS = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".UniqueElements";
		public static final String LOWERCASE = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".LowerCase";
		public static final String UPPERCASE = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".UpperCase";
		public static final String URL = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".URL";
		public static final String DURATION_MIN = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".time.DurationMin";
		public static final String DURATION_MAX = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".time.DurationMax";
		public static final String ALPHABETIC = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Alphabetic";
		public static final String ALPHANUMERIC = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Alphanumeric";
		public static final String NUMERIC = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Numeric";
		public static final String BASE64 = ORG_HIBERNATE_VALIDATOR_CONSTRAINTS + ".Base64";
	}

	public static class JodaTypes {

		private static final String ORG_JODA_TIME = "org.joda.time";

		public static final String READABLE_PARTIAL = ORG_JODA_TIME + ".ReadablePartial";
		public static final String READABLE_INSTANT = ORG_JODA_TIME + ".ReadableInstant";
	}

	public static class JavaMoneyTypes {

		private static final String JAVAX_MONEY = "javax.money";

		public static final String MONETARY_AMOUNT = JAVAX_MONEY + ".MonetaryAmount";

	}

	public static class SupportedForUnwrapTypes {
		public static final String OPTIONAL_INT = "java.util.OptionalInt";
		public static final String OPTIONAL_LONG = "java.util.OptionalLong";
		public static final String OPTIONAL_DOUBLE = "java.util.OptionalDouble";
	}

}
