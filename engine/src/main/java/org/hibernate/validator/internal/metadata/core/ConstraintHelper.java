package org.hibernate.validator.internal.metadata.core;

import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_ASSERT_FALSE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_ASSERT_TRUE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_DECIMAL_MAX;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_DECIMAL_MIN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_DIGITS;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_EMAIL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_FUTURE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_FUTURE_OR_PRESENT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_MAX;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_MIN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NEGATIVE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NEGATIVE_OR_ZERO;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NOT_BLANK;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NOT_EMPTY;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NOT_NULL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_NULL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_PAST;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_PAST_OR_PRESENT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_PATTERN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_POSITIVE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_POSITIVE_OR_ZERO;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.JAKARTA_VALIDATION_CONSTRAINTS_SIZE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ALPHABETIC;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ALPHANUMERIC;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_AR_CUIL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_AR_CUIT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BASE64;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BIC;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BITCOIN_ADDRESS;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_CNPJ;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_CPF;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_RENAVAM;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_TITULO_ELEITORAL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CODE_POINT_LENGTH;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CONTAINS;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CREDIT_CARD_NUMBER;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CURRENCY;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_DATE_TIME_FORMAT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_EAN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ENCODING;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ENDS_WITH;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_FINITE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_HEXADEIMAL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IBAN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IP_ADDRESS;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ISBN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ISSN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IT_CODICE_FISCALE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IT_PARTITA_IVA;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_KOR_KORRRN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LENGTH;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LOWERCASE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LUHN_CHECK;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MOD10_CHECK;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MOD11_CHECK;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MULTIPLE_OF;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NORMALIZED;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NOT_COMPROMISED;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NULL_OR_NOT_BLANK;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NULL_OR_NOT_EMPTY;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NUMERIC;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PARAMETER_SCRIPT_ASSERT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PASSWORD_POLICY;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PASSWORD_STRENGTH;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_NIP;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_PESEL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_REGON;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PORT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PY_RUC;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_RANGE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_RU_INN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_SCRIPT_ASSERT;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_STARTS_WITH;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TIME_DURATION_MAX;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TIME_DURATION_MIN;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TRIMMED;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UNIQUE_ELEMENTS;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UPPERCASE;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_URL;
import static org.hibernate.validator.internal.metadata.core.BuiltinConstraint.ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UUID;
import static org.hibernate.validator.internal.util.logging.Messages.MESSAGES;

import java.lang.annotation.Annotation;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintTarget;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Negative;
import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraintvalidation.ValidationTarget;

import org.hibernate.validator.cfg.ConstraintMapping;
import org.hibernate.validator.constraints.Alphabetic;
import org.hibernate.validator.constraints.Alphanumeric;
import org.hibernate.validator.constraints.BIC;
import org.hibernate.validator.constraints.Base64;
import org.hibernate.validator.constraints.BitcoinAddress;
import org.hibernate.validator.constraints.CodePointLength;
import org.hibernate.validator.constraints.ConstraintComposition;
import org.hibernate.validator.constraints.Contains;
import org.hibernate.validator.constraints.CreditCardNumber;
import org.hibernate.validator.constraints.Currency;
import org.hibernate.validator.constraints.DateTimeFormat;
import org.hibernate.validator.constraints.EAN;
import org.hibernate.validator.constraints.Encoding;
import org.hibernate.validator.constraints.EndsWith;
import org.hibernate.validator.constraints.Finite;
import org.hibernate.validator.constraints.Hexadecimal;
import org.hibernate.validator.constraints.IBAN;
import org.hibernate.validator.constraints.ISBN;
import org.hibernate.validator.constraints.ISSN;
import org.hibernate.validator.constraints.IpAddress;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.LowerCase;
import org.hibernate.validator.constraints.LuhnCheck;
import org.hibernate.validator.constraints.Mod10Check;
import org.hibernate.validator.constraints.Mod11Check;
import org.hibernate.validator.constraints.MultipleOf;
import org.hibernate.validator.constraints.Normalized;
import org.hibernate.validator.constraints.NotCompromised;
import org.hibernate.validator.constraints.NullOrNotBlank;
import org.hibernate.validator.constraints.NullOrNotEmpty;
import org.hibernate.validator.constraints.Numeric;
import org.hibernate.validator.constraints.ParameterScriptAssert;
import org.hibernate.validator.constraints.PasswordPolicy;
import org.hibernate.validator.constraints.PasswordStrength;
import org.hibernate.validator.constraints.Port;
import org.hibernate.validator.constraints.Range;
import org.hibernate.validator.constraints.ScriptAssert;
import org.hibernate.validator.constraints.StartsWith;
import org.hibernate.validator.constraints.Trimmed;
import org.hibernate.validator.constraints.URL;
import org.hibernate.validator.constraints.UUID;
import org.hibernate.validator.constraints.UniqueElements;
import org.hibernate.validator.constraints.UpperCase;
import org.hibernate.validator.constraints.ar.CUIL;
import org.hibernate.validator.constraints.ar.CUIT;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.hibernate.validator.constraints.br.RENAVAM;
import org.hibernate.validator.constraints.br.TituloEleitoral;
import org.hibernate.validator.constraints.it.CodiceFiscale;
import org.hibernate.validator.constraints.it.PartitaIVA;
import org.hibernate.validator.constraints.kor.KorRRN;
import org.hibernate.validator.constraints.pl.NIP;
import org.hibernate.validator.constraints.pl.PESEL;
import org.hibernate.validator.constraints.pl.REGON;
import org.hibernate.validator.constraints.py.RUC;
import org.hibernate.validator.constraints.ru.INN;
import org.hibernate.validator.constraints.time.DurationMax;
import org.hibernate.validator.constraints.time.DurationMin;
import org.hibernate.validator.internal.constraintvalidators.bv.AssertFalseValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.AssertTrueValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.DigitsValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.DigitsValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.EmailValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.NotBlankValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.NotNullValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.NullValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.PatternValidator;
import org.hibernate.validator.internal.constraintvalidators.bv.money.CurrencyValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.DecimalMaxValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.DecimalMinValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.DigitsValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.MaxValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.MinValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.NegativeOrZeroValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.NegativeValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.PositiveOrZeroValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.money.PositiveValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArray;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfBoolean;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfByte;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfChar;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfInt;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfLong;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForArraysOfShort;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForCollection;
import org.hibernate.validator.internal.constraintvalidators.bv.notempty.NotEmptyValidatorForMap;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MaxValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.MinValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMaxValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.bound.decimal.DecimalMinValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeOrZeroValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.NegativeValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveOrZeroValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.bv.number.sign.PositiveValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArray;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfBoolean;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfByte;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfChar;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfDouble;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfFloat;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfInt;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfLong;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForArraysOfShort;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForCollection;
import org.hibernate.validator.internal.constraintvalidators.bv.size.SizeValidatorForMap;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForCalendar;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForHijrahDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForJapaneseDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForLocalDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForLocalDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForLocalTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForMinguoDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForMonthDay;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForOffsetDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForOffsetTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForReadableInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForReadablePartial;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForThaiBuddhistDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForYear;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForYearMonth;
import org.hibernate.validator.internal.constraintvalidators.bv.time.future.FutureValidatorForZonedDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForCalendar;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForHijrahDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForJapaneseDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForLocalDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForLocalDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForLocalTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForMinguoDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForMonthDay;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForOffsetDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForOffsetTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForReadableInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForReadablePartial;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForThaiBuddhistDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForYear;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForYearMonth;
import org.hibernate.validator.internal.constraintvalidators.bv.time.futureorpresent.FutureOrPresentValidatorForZonedDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForCalendar;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForHijrahDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForJapaneseDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForLocalDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForLocalDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForLocalTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForMinguoDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForMonthDay;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForOffsetDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForOffsetTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForReadableInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForReadablePartial;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForThaiBuddhistDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForYear;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForYearMonth;
import org.hibernate.validator.internal.constraintvalidators.bv.time.past.PastValidatorForZonedDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForCalendar;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForHijrahDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForJapaneseDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForLocalDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForLocalDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForLocalTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForMinguoDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForMonthDay;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForOffsetDateTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForOffsetTime;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForReadableInstant;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForReadablePartial;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForThaiBuddhistDate;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForYear;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForYearMonth;
import org.hibernate.validator.internal.constraintvalidators.bv.time.pastorpresent.PastOrPresentValidatorForZonedDateTime;
import org.hibernate.validator.internal.constraintvalidators.hv.AlphabeticValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.AlphanumericValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.BICValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.Base64Validator;
import org.hibernate.validator.internal.constraintvalidators.hv.BitcoinAddressValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.CodePointLengthValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ContainsValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.CreditCardNumberValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.DateTimeFormatValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.EANValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.EncodingValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.EndsWithValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.FiniteValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.hv.FiniteValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.hv.HexadecimalValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.IBANValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ISBNValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ISSNValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.IpAddressValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.LengthValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.LowerCaseValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.LuhnCheckValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.Mod10CheckValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.Mod11CheckValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.hv.MultipleOfValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.hv.NormalizedValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotBlankValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArray;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfBoolean;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfByte;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfChar;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfDouble;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfFloat;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfInt;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfLong;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForArraysOfShort;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForCollection;
import org.hibernate.validator.internal.constraintvalidators.hv.NullOrNotEmptyValidatorForMap;
import org.hibernate.validator.internal.constraintvalidators.hv.NumericValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ParameterScriptAssertValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.hv.PortValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForBigDecimal;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForBigInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForByte;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForDouble;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForFloat;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForInteger;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForLong;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForMonetaryAmount;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForNumber;
import org.hibernate.validator.internal.constraintvalidators.hv.RangeValidatorForShort;
import org.hibernate.validator.internal.constraintvalidators.hv.ScriptAssertValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.StartsWithValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.TrimmedValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.URLValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.UUIDValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.UniqueElementsValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.UpperCaseValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ar.CUILValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ar.CUITValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.br.CNPJValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.br.CPFValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.br.RENAVAMValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.br.TituloEleitoralValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.it.CodiceFiscaleValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.it.PartitaIVAValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.kor.KorRRNValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.password.NotCompromisedValidatorForCharArray;
import org.hibernate.validator.internal.constraintvalidators.hv.password.NotCompromisedValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.password.PasswordPolicyValidatorForCharArray;
import org.hibernate.validator.internal.constraintvalidators.hv.password.PasswordPolicyValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.password.PasswordStrengthValidatorForCharArray;
import org.hibernate.validator.internal.constraintvalidators.hv.password.PasswordStrengthValidatorForCharSequence;
import org.hibernate.validator.internal.constraintvalidators.hv.pl.NIPValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.pl.PESELValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.pl.REGONValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.py.RUCValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.ru.INNValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.time.DurationMaxValidator;
import org.hibernate.validator.internal.constraintvalidators.hv.time.DurationMinValidator;
import org.hibernate.validator.internal.engine.constraintvalidation.ConstraintValidatorDescriptor;
import org.hibernate.validator.internal.util.CollectionHelper;
import org.hibernate.validator.internal.util.Contracts;
import org.hibernate.validator.internal.util.actions.GetAnnotationAttribute;
import org.hibernate.validator.internal.util.actions.GetDeclaredMethods;
import org.hibernate.validator.internal.util.actions.GetMethod;
import org.hibernate.validator.internal.util.actions.IsClassPresent;
import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;
import org.hibernate.validator.internal.util.stereotypes.Immutable;

/**
 * Keeps track of builtin constraints and their validator implementations, as well as already resolved validator definitions.
 *
 * @author Hardy Ferentschik
 * @author Alaa Nassef
 * @author Gunnar Morling
 * @author Guillaume Smet
 */
public abstract class ConstraintHelper {

	public static final String GROUPS = "groups";
	public static final String PAYLOAD = "payload";
	public static final String MESSAGE = "message";
	public static final String VALIDATION_APPLIES_TO = "validationAppliesTo";

	private static final List<String> SUPPORTED_VALID_METHODS = Collections.singletonList( VALIDATION_APPLIES_TO );

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );
	private static final String JODA_TIME_CLASS_NAME = "org.joda.time.ReadableInstant";
	private static final String JAVA_MONEY_CLASS_NAME = "javax.money.MonetaryAmount";

	private final ConcurrentMap<Class<? extends Annotation>, Boolean> externalConstraints = new ConcurrentHashMap<>();

	private final ConcurrentMap<Class<? extends Annotation>, Boolean> multiValueConstraints = new ConcurrentHashMap<>();

	private final ValidatorDescriptorMap validatorDescriptors = new ValidatorDescriptorMap();

	private Boolean javaMoneyInClasspath;

	private Boolean jodaTimeInClassPath;

	public static ConstraintHelper forAllBuiltinConstraints() {
		return new StaticConstraintHelper();
	}

	public static ConstraintHelper forBuiltinConstraints(Set<String> enabledConstraints, boolean attemptToResolveMissingBuiltInConstraintsOnTheFly) {
		Set<BuiltinConstraint> builtinConstraints = BuiltinConstraint.resolve( enabledConstraints );
		if ( attemptToResolveMissingBuiltInConstraintsOnTheFly ) {
			return new DynamicConstraintHelper( builtinConstraints );
		}
		else {
			return new StaticConstraintHelper( builtinConstraints );
		}
	}

	@SuppressWarnings("deprecation")
	protected Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> resolve(Set<BuiltinConstraint> enabledBuiltinConstraints) {
		if ( enabledBuiltinConstraints.isEmpty() ) {
			return Collections.emptyMap();
		}

		Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> tmpConstraints = new HashMap<>();

		// Bean Validation constraints

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_ASSERT_FALSE ) ) {
			putBuiltinConstraint( tmpConstraints, AssertFalse.class, AssertFalseValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_ASSERT_TRUE ) ) {
			putBuiltinConstraint( tmpConstraints, AssertTrue.class, AssertTrueValidator.class );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_DECIMAL_MAX ) ) {
			List<Class<? extends ConstraintValidator<DecimalMax, ?>>> decimalMaxValidators = new ArrayList<>();
			decimalMaxValidators.add( DecimalMaxValidatorForBigDecimal.class );
			decimalMaxValidators.add( DecimalMaxValidatorForBigInteger.class );
			decimalMaxValidators.add( DecimalMaxValidatorForByte.class );
			decimalMaxValidators.add( DecimalMaxValidatorForDouble.class );
			decimalMaxValidators.add( DecimalMaxValidatorForFloat.class );
			decimalMaxValidators.add( DecimalMaxValidatorForLong.class );
			decimalMaxValidators.add( DecimalMaxValidatorForInteger.class );
			decimalMaxValidators.add( DecimalMaxValidatorForNumber.class );
			decimalMaxValidators.add( DecimalMaxValidatorForShort.class );
			decimalMaxValidators.add( DecimalMaxValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				decimalMaxValidators.add( DecimalMaxValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, DecimalMax.class, decimalMaxValidators );
		}
		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_DECIMAL_MIN ) ) {
			List<Class<? extends ConstraintValidator<DecimalMin, ?>>> decimalMinValidators = new ArrayList<>();
			decimalMinValidators.add( DecimalMinValidatorForBigDecimal.class );
			decimalMinValidators.add( DecimalMinValidatorForBigInteger.class );
			decimalMinValidators.add( DecimalMinValidatorForByte.class );
			decimalMinValidators.add( DecimalMinValidatorForDouble.class );
			decimalMinValidators.add( DecimalMinValidatorForFloat.class );
			decimalMinValidators.add( DecimalMinValidatorForLong.class );
			decimalMinValidators.add( DecimalMinValidatorForInteger.class );
			decimalMinValidators.add( DecimalMinValidatorForNumber.class );
			decimalMinValidators.add( DecimalMinValidatorForShort.class );
			decimalMinValidators.add( DecimalMinValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				decimalMinValidators.add( DecimalMinValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, DecimalMin.class, decimalMinValidators );
		}
		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_DIGITS ) ) {
			List<Class<? extends ConstraintValidator<Digits, ?>>> digitsValidators = new ArrayList<>();
			digitsValidators.add( DigitsValidatorForCharSequence.class );
			digitsValidators.add( DigitsValidatorForNumber.class );
			if ( isJavaMoneyInClasspath() ) {
				digitsValidators.add( DigitsValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Digits.class, digitsValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_EMAIL ) ) {
			putBuiltinConstraint( tmpConstraints, Email.class, EmailValidator.class );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_FUTURE ) ) {
			List<Class<? extends ConstraintValidator<Future, ?>>> futureValidators = new ArrayList<>( 18 );
			futureValidators.add( FutureValidatorForCalendar.class );
			futureValidators.add( FutureValidatorForDate.class );
			if ( isJodaTimeInClasspath() ) {
				futureValidators.add( FutureValidatorForReadableInstant.class );
				futureValidators.add( FutureValidatorForReadablePartial.class );
			}
			// Java 8 date/time API validators
			futureValidators.add( FutureValidatorForHijrahDate.class );
			futureValidators.add( FutureValidatorForInstant.class );
			futureValidators.add( FutureValidatorForJapaneseDate.class );
			futureValidators.add( FutureValidatorForLocalDate.class );
			futureValidators.add( FutureValidatorForLocalDateTime.class );
			futureValidators.add( FutureValidatorForLocalTime.class );
			futureValidators.add( FutureValidatorForMinguoDate.class );
			futureValidators.add( FutureValidatorForMonthDay.class );
			futureValidators.add( FutureValidatorForOffsetDateTime.class );
			futureValidators.add( FutureValidatorForOffsetTime.class );
			futureValidators.add( FutureValidatorForThaiBuddhistDate.class );
			futureValidators.add( FutureValidatorForYear.class );
			futureValidators.add( FutureValidatorForYearMonth.class );
			futureValidators.add( FutureValidatorForZonedDateTime.class );

			putBuiltinConstraints( tmpConstraints, Future.class, futureValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_FUTURE_OR_PRESENT ) ) {
			List<Class<? extends ConstraintValidator<FutureOrPresent, ?>>> futureOrPresentValidators = new ArrayList<>( 18 );
			futureOrPresentValidators.add( FutureOrPresentValidatorForCalendar.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForDate.class );
			if ( isJodaTimeInClasspath() ) {
				futureOrPresentValidators.add( FutureOrPresentValidatorForReadableInstant.class );
				futureOrPresentValidators.add( FutureOrPresentValidatorForReadablePartial.class );
			}
			// Java 8 date/time API validators
			futureOrPresentValidators.add( FutureOrPresentValidatorForHijrahDate.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForInstant.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForJapaneseDate.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForLocalDate.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForLocalDateTime.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForLocalTime.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForMinguoDate.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForMonthDay.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForOffsetDateTime.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForOffsetTime.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForThaiBuddhistDate.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForYear.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForYearMonth.class );
			futureOrPresentValidators.add( FutureOrPresentValidatorForZonedDateTime.class );

			putBuiltinConstraints( tmpConstraints, FutureOrPresent.class, futureOrPresentValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_MAX ) ) {
			List<Class<? extends ConstraintValidator<Max, ?>>> maxValidators = new ArrayList<>();
			maxValidators.add( MaxValidatorForBigDecimal.class );
			maxValidators.add( MaxValidatorForBigInteger.class );
			maxValidators.add( MaxValidatorForByte.class );
			maxValidators.add( MaxValidatorForDouble.class );
			maxValidators.add( MaxValidatorForFloat.class );
			maxValidators.add( MaxValidatorForInteger.class );
			maxValidators.add( MaxValidatorForLong.class );
			maxValidators.add( MaxValidatorForNumber.class );
			maxValidators.add( MaxValidatorForShort.class );
			maxValidators.add( MaxValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				maxValidators.add( MaxValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Max.class, maxValidators );
		}
		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_MIN ) ) {
			List<Class<? extends ConstraintValidator<Min, ?>>> minValidators = new ArrayList<>();
			minValidators.add( MinValidatorForBigDecimal.class );
			minValidators.add( MinValidatorForBigInteger.class );
			minValidators.add( MinValidatorForByte.class );
			minValidators.add( MinValidatorForDouble.class );
			minValidators.add( MinValidatorForFloat.class );
			minValidators.add( MinValidatorForInteger.class );
			minValidators.add( MinValidatorForLong.class );
			minValidators.add( MinValidatorForNumber.class );
			minValidators.add( MinValidatorForShort.class );
			minValidators.add( MinValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				minValidators.add( MinValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Min.class, minValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NEGATIVE ) ) {
			List<Class<? extends ConstraintValidator<Negative, ?>>> negativeValidators = new ArrayList<>();
			negativeValidators.add( NegativeValidatorForBigDecimal.class );
			negativeValidators.add( NegativeValidatorForBigInteger.class );
			negativeValidators.add( NegativeValidatorForDouble.class );
			negativeValidators.add( NegativeValidatorForFloat.class );
			negativeValidators.add( NegativeValidatorForLong.class );
			negativeValidators.add( NegativeValidatorForInteger.class );
			negativeValidators.add( NegativeValidatorForShort.class );
			negativeValidators.add( NegativeValidatorForByte.class );
			negativeValidators.add( NegativeValidatorForNumber.class );
			negativeValidators.add( NegativeValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				negativeValidators.add( NegativeValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Negative.class, negativeValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NEGATIVE_OR_ZERO ) ) {
			List<Class<? extends ConstraintValidator<NegativeOrZero, ?>>> negativeOrZeroValidators = new ArrayList<>();
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForBigDecimal.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForBigInteger.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForDouble.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForFloat.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForLong.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForInteger.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForShort.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForByte.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForNumber.class );
			negativeOrZeroValidators.add( NegativeOrZeroValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				negativeOrZeroValidators.add( NegativeOrZeroValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, NegativeOrZero.class, negativeOrZeroValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NOT_BLANK ) ) {
			putBuiltinConstraint( tmpConstraints, NotBlank.class, NotBlankValidator.class );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NOT_EMPTY ) ) {
			List<Class<? extends ConstraintValidator<NotEmpty, ?>>> notEmptyValidators = new ArrayList<>( 11 );
			notEmptyValidators.add( NotEmptyValidatorForCharSequence.class );
			notEmptyValidators.add( NotEmptyValidatorForCollection.class );
			notEmptyValidators.add( NotEmptyValidatorForArray.class );
			notEmptyValidators.add( NotEmptyValidatorForMap.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfBoolean.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfByte.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfChar.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfDouble.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfFloat.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfInt.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfLong.class );
			notEmptyValidators.add( NotEmptyValidatorForArraysOfShort.class );
			putBuiltinConstraints( tmpConstraints, NotEmpty.class, notEmptyValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NOT_NULL ) ) {
			putBuiltinConstraint( tmpConstraints, NotNull.class, NotNullValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_NULL ) ) {
			putBuiltinConstraint( tmpConstraints, Null.class, NullValidator.class );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_PAST ) ) {
			List<Class<? extends ConstraintValidator<Past, ?>>> pastValidators = new ArrayList<>( 18 );
			pastValidators.add( PastValidatorForCalendar.class );
			pastValidators.add( PastValidatorForDate.class );
			if ( isJodaTimeInClasspath() ) {
				pastValidators.add( PastValidatorForReadableInstant.class );
				pastValidators.add( PastValidatorForReadablePartial.class );
			}
			// Java 8 date/time API validators
			pastValidators.add( PastValidatorForHijrahDate.class );
			pastValidators.add( PastValidatorForInstant.class );
			pastValidators.add( PastValidatorForJapaneseDate.class );
			pastValidators.add( PastValidatorForLocalDate.class );
			pastValidators.add( PastValidatorForLocalDateTime.class );
			pastValidators.add( PastValidatorForLocalTime.class );
			pastValidators.add( PastValidatorForMinguoDate.class );
			pastValidators.add( PastValidatorForMonthDay.class );
			pastValidators.add( PastValidatorForOffsetDateTime.class );
			pastValidators.add( PastValidatorForOffsetTime.class );
			pastValidators.add( PastValidatorForThaiBuddhistDate.class );
			pastValidators.add( PastValidatorForYear.class );
			pastValidators.add( PastValidatorForYearMonth.class );
			pastValidators.add( PastValidatorForZonedDateTime.class );

			putBuiltinConstraints( tmpConstraints, Past.class, pastValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_PAST_OR_PRESENT ) ) {
			List<Class<? extends ConstraintValidator<PastOrPresent, ?>>> pastOrPresentValidators = new ArrayList<>( 18 );
			pastOrPresentValidators.add( PastOrPresentValidatorForCalendar.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForDate.class );
			if ( isJodaTimeInClasspath() ) {
				pastOrPresentValidators.add( PastOrPresentValidatorForReadableInstant.class );
				pastOrPresentValidators.add( PastOrPresentValidatorForReadablePartial.class );
			}
			// Java 8 date/time API validators
			pastOrPresentValidators.add( PastOrPresentValidatorForHijrahDate.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForInstant.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForJapaneseDate.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForLocalDate.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForLocalDateTime.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForLocalTime.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForMinguoDate.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForMonthDay.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForOffsetDateTime.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForOffsetTime.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForThaiBuddhistDate.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForYear.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForYearMonth.class );
			pastOrPresentValidators.add( PastOrPresentValidatorForZonedDateTime.class );

			putBuiltinConstraints( tmpConstraints, PastOrPresent.class, pastOrPresentValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_PATTERN ) ) {
			putBuiltinConstraint( tmpConstraints, Pattern.class, PatternValidator.class );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_POSITIVE ) ) {
			List<Class<? extends ConstraintValidator<Positive, ?>>> positiveValidators = new ArrayList<>();
			positiveValidators.add( PositiveValidatorForBigDecimal.class );
			positiveValidators.add( PositiveValidatorForBigInteger.class );
			positiveValidators.add( PositiveValidatorForDouble.class );
			positiveValidators.add( PositiveValidatorForFloat.class );
			positiveValidators.add( PositiveValidatorForLong.class );
			positiveValidators.add( PositiveValidatorForInteger.class );
			positiveValidators.add( PositiveValidatorForShort.class );
			positiveValidators.add( PositiveValidatorForByte.class );
			positiveValidators.add( PositiveValidatorForNumber.class );
			positiveValidators.add( PositiveValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				positiveValidators.add( PositiveValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Positive.class, positiveValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_POSITIVE_OR_ZERO ) ) {
			List<Class<? extends ConstraintValidator<PositiveOrZero, ?>>> positiveOrZeroValidators = new ArrayList<>();
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForBigDecimal.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForBigInteger.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForDouble.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForFloat.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForLong.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForInteger.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForShort.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForByte.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForNumber.class );
			positiveOrZeroValidators.add( PositiveOrZeroValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				positiveOrZeroValidators.add( PositiveOrZeroValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, PositiveOrZero.class, positiveOrZeroValidators );
		}

		if ( enabledBuiltinConstraints.contains( JAKARTA_VALIDATION_CONSTRAINTS_SIZE ) ) {
			List<Class<? extends ConstraintValidator<Size, ?>>> sizeValidators = new ArrayList<>( 11 );
			sizeValidators.add( SizeValidatorForCharSequence.class );
			sizeValidators.add( SizeValidatorForCollection.class );
			sizeValidators.add( SizeValidatorForArray.class );
			sizeValidators.add( SizeValidatorForMap.class );
			sizeValidators.add( SizeValidatorForArraysOfBoolean.class );
			sizeValidators.add( SizeValidatorForArraysOfByte.class );
			sizeValidators.add( SizeValidatorForArraysOfChar.class );
			sizeValidators.add( SizeValidatorForArraysOfDouble.class );
			sizeValidators.add( SizeValidatorForArraysOfFloat.class );
			sizeValidators.add( SizeValidatorForArraysOfInt.class );
			sizeValidators.add( SizeValidatorForArraysOfLong.class );
			sizeValidators.add( SizeValidatorForArraysOfShort.class );
			putBuiltinConstraints( tmpConstraints, Size.class, sizeValidators );
		}

		// Hibernate Validator specific constraints

		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_AR_CUIL ) ) {
			putBuiltinConstraint( tmpConstraints, CUIL.class, CUILValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_AR_CUIT ) ) {
			putBuiltinConstraint( tmpConstraints, CUIT.class, CUITValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_CNPJ ) ) {
			putBuiltinConstraint( tmpConstraints, CNPJ.class, CNPJValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_CPF ) ) {
			putBuiltinConstraint( tmpConstraints, CPF.class, CPFValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CURRENCY ) && isJavaMoneyInClasspath() ) {
			putBuiltinConstraint( tmpConstraints, Currency.class, CurrencyValidatorForMonetaryAmount.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CREDIT_CARD_NUMBER ) ) {
			putBuiltinConstraint( tmpConstraints, CreditCardNumber.class, CreditCardNumberValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_DATE_TIME_FORMAT ) ) {
			putBuiltinConstraint( tmpConstraints, DateTimeFormat.class, DateTimeFormatValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TIME_DURATION_MAX ) ) {
			putBuiltinConstraint( tmpConstraints, DurationMax.class, DurationMaxValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TIME_DURATION_MIN ) ) {
			putBuiltinConstraint( tmpConstraints, DurationMin.class, DurationMinValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_EAN ) ) {
			putBuiltinConstraint( tmpConstraints, EAN.class, EANValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ENCODING ) ) {
			putBuiltinConstraint( tmpConstraints, Encoding.class, EncodingValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ENDS_WITH ) ) {
			putBuiltinConstraint( tmpConstraints, EndsWith.class, EndsWithValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_FINITE ) ) {
			putBuiltinConstraints( tmpConstraints, Finite.class, Arrays.asList(
					FiniteValidatorForDouble.class,
					FiniteValidatorForFloat.class
			) );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_HEXADEIMAL ) ) {
			putBuiltinConstraint( tmpConstraints, Hexadecimal.class, HexadecimalValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IBAN ) ) {
			putBuiltinConstraint( tmpConstraints, IBAN.class, IBANValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IP_ADDRESS ) ) {
			putBuiltinConstraint( tmpConstraints, IpAddress.class, IpAddressValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ISBN ) ) {
			putBuiltinConstraint( tmpConstraints, ISBN.class, ISBNValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ISSN ) ) {
			putBuiltinConstraint( tmpConstraints, ISSN.class, ISSNValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LENGTH ) ) {
			putBuiltinConstraint( tmpConstraints, Length.class, LengthValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CODE_POINT_LENGTH ) ) {
			putBuiltinConstraint( tmpConstraints, CodePointLength.class, CodePointLengthValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_CONTAINS ) ) {
			putBuiltinConstraint( tmpConstraints, Contains.class, ContainsValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LOWERCASE ) ) {
			putBuiltinConstraint( tmpConstraints, LowerCase.class, LowerCaseValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_LUHN_CHECK ) ) {
			putBuiltinConstraint( tmpConstraints, LuhnCheck.class, LuhnCheckValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MOD10_CHECK ) ) {
			putBuiltinConstraint( tmpConstraints, Mod10Check.class, Mod10CheckValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MOD11_CHECK ) ) {
			putBuiltinConstraint( tmpConstraints, Mod11Check.class, Mod11CheckValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_MULTIPLE_OF ) ) {
			List<Class<? extends ConstraintValidator<MultipleOf, ?>>> multipleOfValidators = new ArrayList<>( 5 );
			multipleOfValidators.add( MultipleOfValidatorForBigInteger.class );
			multipleOfValidators.add( MultipleOfValidatorForByte.class );
			multipleOfValidators.add( MultipleOfValidatorForInteger.class );
			multipleOfValidators.add( MultipleOfValidatorForLong.class );
			multipleOfValidators.add( MultipleOfValidatorForShort.class );
			putBuiltinConstraints( tmpConstraints, MultipleOf.class, multipleOfValidators );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NORMALIZED ) ) {
			putBuiltinConstraint( tmpConstraints, Normalized.class, NormalizedValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NULL_OR_NOT_BLANK ) ) {
			putBuiltinConstraint( tmpConstraints, NullOrNotBlank.class, NullOrNotBlankValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NULL_OR_NOT_EMPTY ) ) {
			List<Class<? extends ConstraintValidator<NullOrNotEmpty, ?>>> nullOrNotEmptyValidators = new ArrayList<>( 12 );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForCharSequence.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForCollection.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArray.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForMap.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfBoolean.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfByte.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfChar.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfDouble.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfFloat.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfInt.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfLong.class );
			nullOrNotEmptyValidators.add( NullOrNotEmptyValidatorForArraysOfShort.class );
			putBuiltinConstraints( tmpConstraints, NullOrNotEmpty.class, nullOrNotEmptyValidators );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_NIP ) ) {
			putBuiltinConstraint( tmpConstraints, NIP.class, NIPValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PARAMETER_SCRIPT_ASSERT ) ) {
			putBuiltinConstraint( tmpConstraints, ParameterScriptAssert.class, ParameterScriptAssertValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_PESEL ) ) {
			putBuiltinConstraint( tmpConstraints, PESEL.class, PESELValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PORT ) ) {
			List<Class<? extends ConstraintValidator<Port, ?>>> portValidators = new ArrayList<>();
			portValidators.add( PortValidatorForBigDecimal.class );
			portValidators.add( PortValidatorForBigInteger.class );
			portValidators.add( PortValidatorForByte.class );
			portValidators.add( PortValidatorForDouble.class );
			portValidators.add( PortValidatorForFloat.class );
			portValidators.add( PortValidatorForInteger.class );
			portValidators.add( PortValidatorForLong.class );
			portValidators.add( PortValidatorForNumber.class );
			portValidators.add( PortValidatorForShort.class );
			portValidators.add( PortValidatorForCharSequence.class );
			putBuiltinConstraints( tmpConstraints, Port.class, portValidators );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_RANGE ) ) {
			List<Class<? extends ConstraintValidator<Range, ?>>> rangeValidators = new ArrayList<>();
			rangeValidators.add( RangeValidatorForBigDecimal.class );
			rangeValidators.add( RangeValidatorForBigInteger.class );
			rangeValidators.add( RangeValidatorForByte.class );
			rangeValidators.add( RangeValidatorForDouble.class );
			rangeValidators.add( RangeValidatorForFloat.class );
			rangeValidators.add( RangeValidatorForInteger.class );
			rangeValidators.add( RangeValidatorForLong.class );
			rangeValidators.add( RangeValidatorForNumber.class );
			rangeValidators.add( RangeValidatorForShort.class );
			rangeValidators.add( RangeValidatorForCharSequence.class );
			if ( isJavaMoneyInClasspath() ) {
				rangeValidators.add( RangeValidatorForMonetaryAmount.class );
			}
			putBuiltinConstraints( tmpConstraints, Range.class, rangeValidators );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IT_CODICE_FISCALE ) ) {
			putBuiltinConstraint( tmpConstraints, CodiceFiscale.class, CodiceFiscaleValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_IT_PARTITA_IVA ) ) {
			putBuiltinConstraint( tmpConstraints, PartitaIVA.class, PartitaIVAValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_KOR_KORRRN ) ) {
			putBuiltinConstraint( tmpConstraints, KorRRN.class, KorRRNValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PL_REGON ) ) {
			putBuiltinConstraint( tmpConstraints, REGON.class, REGONValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PY_RUC ) ) {
			putBuiltinConstraint( tmpConstraints, RUC.class, RUCValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_RU_INN ) ) {
			putBuiltinConstraint( tmpConstraints, INN.class, INNValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_SCRIPT_ASSERT ) ) {
			putBuiltinConstraint( tmpConstraints, ScriptAssert.class, ScriptAssertValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_STARTS_WITH ) ) {
			putBuiltinConstraint( tmpConstraints, StartsWith.class, StartsWithValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_TRIMMED ) ) {
			putBuiltinConstraint( tmpConstraints, Trimmed.class, TrimmedValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_RENAVAM ) ) {
			putBuiltinConstraint( tmpConstraints, RENAVAM.class, RENAVAMValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BR_TITULO_ELEITORAL ) ) {
			putBuiltinConstraint( tmpConstraints, TituloEleitoral.class, TituloEleitoralValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UNIQUE_ELEMENTS ) ) {
			putBuiltinConstraint( tmpConstraints, UniqueElements.class, UniqueElementsValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UPPERCASE ) ) {
			putBuiltinConstraint( tmpConstraints, UpperCase.class, UpperCaseValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_URL ) ) {
			putBuiltinConstraint( tmpConstraints, URL.class, URLValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_UUID ) ) {
			putBuiltinConstraint( tmpConstraints, UUID.class, UUIDValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BIC ) ) {
			putBuiltinConstraint( tmpConstraints, BIC.class, BICValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BITCOIN_ADDRESS ) ) {
			putBuiltinConstraint( tmpConstraints, BitcoinAddress.class, BitcoinAddressValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NOT_COMPROMISED ) ) {
			putBuiltinConstraints( tmpConstraints, NotCompromised.class, Arrays.asList(
					NotCompromisedValidatorForCharSequence.class,
					NotCompromisedValidatorForCharArray.class
			) );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PASSWORD_POLICY ) ) {
			putBuiltinConstraints( tmpConstraints, PasswordPolicy.class, Arrays.asList(
					PasswordPolicyValidatorForCharSequence.class,
					PasswordPolicyValidatorForCharArray.class
			) );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_PASSWORD_STRENGTH ) ) {
			putBuiltinConstraints( tmpConstraints, PasswordStrength.class, Arrays.asList(
					PasswordStrengthValidatorForCharSequence.class,
					PasswordStrengthValidatorForCharArray.class
			) );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ALPHABETIC ) ) {
			putBuiltinConstraint( tmpConstraints, Alphabetic.class, AlphabeticValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_ALPHANUMERIC ) ) {
			putBuiltinConstraint( tmpConstraints, Alphanumeric.class, AlphanumericValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_NUMERIC ) ) {
			putBuiltinConstraint( tmpConstraints, Numeric.class, NumericValidator.class );
		}
		if ( enabledBuiltinConstraints.contains( ORG_HIBERNATE_VALIDATOR_CONSTRAINTS_BASE64 ) ) {
			putBuiltinConstraint( tmpConstraints, Base64.class, Base64Validator.class );
		}

		return tmpConstraints;
	}

	private static <A extends Annotation> void putBuiltinConstraint(
			Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> validators,
			Class<A> constraintType
	) {
		validators.put( constraintType, Collections.emptyList() );
	}

	private static <A extends Annotation> void putBuiltinConstraint(
			Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> validators,
			Class<A> constraintType, Class<? extends ConstraintValidator<A, ?>> validatorType
	) {
		validators.put( constraintType, Collections.singletonList( ConstraintValidatorDescriptor.forBuiltinClass( validatorType, constraintType ) ) );
	}

	private static <A extends Annotation> void putBuiltinConstraints(
			Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> validators,
			Class<A> constraintType, List<Class<? extends ConstraintValidator<A, ?>>> validatorTypes
	) {
		List<ConstraintValidatorDescriptor<?>> descriptors = new ArrayList<>( validatorTypes.size() );

		for ( Class<? extends ConstraintValidator<A, ?>> validatorType : validatorTypes ) {
			descriptors.add( ConstraintValidatorDescriptor.forBuiltinClass( validatorType, constraintType ) );
		}

		validators.put( constraintType, CollectionHelper.toImmutableList( descriptors ) );
	}

	private boolean isBuiltinConstraint(Class<? extends Annotation> annotationType) {
		return BuiltinConstraint.isBuiltin( annotationType.getName() );
	}

	public static Set<String> getBuiltinConstraints() {
		return BuiltinConstraint.set();
	}

	/**
	 * Returns the constraint validator classes for the given constraint
	 * annotation type, as retrieved from
	 *
	 * <ul>
	 * <li>{@link Constraint#validatedBy()},
	 * <li>internally registered validators for built-in constraints</li>
	 * <li>XML configuration and</li>
	 * <li>programmatically registered validators (see
	 * {@link ConstraintMapping#constraintDefinition(Class)}).</li>
	 * </ul>
	 *
	 * The result is cached internally.
	 *
	 * @param annotationType The constraint annotation type.
	 * @param <A> the type of the annotation
	 * @return The validator classes for the given type.
	 */
	public <A extends Annotation> List<ConstraintValidatorDescriptor<A>> getAllValidatorDescriptors(Class<A> annotationType) {
		Contracts.assertNotNull( annotationType, MESSAGES.classCannotBeNull() );
		return validatorDescriptors.computeIfAbsent( annotationType, a -> getDefaultValidatorDescriptors( a ) );
	}

	/**
	 * Returns those validator descriptors for the given constraint annotation
	 * matching the given target.
	 *
	 * @param annotationType The annotation of interest.
	 * @param validationTarget The target, either annotated element or parameters.
	 * @param <A> the type of the annotation
	 * @return A list with matching validator descriptors.
	 */
	public <A extends Annotation> List<ConstraintValidatorDescriptor<A>> findValidatorDescriptors(Class<A> annotationType, ValidationTarget validationTarget) {
		return getAllValidatorDescriptors( annotationType ).stream()
				.filter( d -> supportsValidationTarget( d, validationTarget ) )
				.collect( Collectors.toList() );
	}

	private boolean supportsValidationTarget(ConstraintValidatorDescriptor<?> validatorDescriptor, ValidationTarget target) {
		return validatorDescriptor.getValidationTargets().contains( target );
	}

	/**
	 * Registers the given validator descriptors with the given constraint
	 * annotation type.
	 *
	 * @param annotationType The constraint annotation type
	 * @param validatorDescriptors The validator descriptors to register
	 * @param keepExistingClasses Whether already-registered validators should be kept or not
	 * @param <A> the type of the annotation
	 */
	public <A extends Annotation> void putValidatorDescriptors(Class<A> annotationType, List<ConstraintValidatorDescriptor<A>> validatorDescriptors, boolean keepExistingClasses) {

		List<ConstraintValidatorDescriptor<A>> validatorDescriptorsToAdd = new ArrayList<>();

		if ( keepExistingClasses ) {
			List<ConstraintValidatorDescriptor<A>> existingvalidatorDescriptors = getAllValidatorDescriptors( annotationType );
			if ( existingvalidatorDescriptors != null ) {
				validatorDescriptorsToAdd.addAll( 0, existingvalidatorDescriptors );
			}
		}

		validatorDescriptorsToAdd.addAll( validatorDescriptors );

		this.validatorDescriptors.put( annotationType, CollectionHelper.toImmutableList( validatorDescriptorsToAdd ) );
	}

	/**
	 * Checks whether a given annotation is a multi value constraint or not.
	 *
	 * @param annotationType the annotation type to check.
	 * @return {@code true} if the specified annotation is a multi value constraints, {@code false}
	 * otherwise.
	 */
	public boolean isMultiValueConstraint(Class<? extends Annotation> annotationType) {
		if ( isJdkAnnotation( annotationType ) ) {
			return false;
		}

		return multiValueConstraints.computeIfAbsent( annotationType, a -> {
			boolean isMultiValueConstraint = false;
			final Method method = GetMethod.action( a, "value" );
			if ( method != null ) {
				Class<?> returnType = method.getReturnType();
				if ( returnType.isArray() && returnType.getComponentType().isAnnotation() ) {
					@SuppressWarnings("unchecked")
					Class<? extends Annotation> componentType = (Class<? extends Annotation>) returnType.getComponentType();
					if ( isConstraintAnnotation( componentType ) ) {
						isMultiValueConstraint = Boolean.TRUE;
					}
					else {
						isMultiValueConstraint = Boolean.FALSE;
					}
				}
			}
			return isMultiValueConstraint;
		} );
	}

	/**
	 * Returns the constraints which are part of the given multi-value constraint.
	 * <p>
	 * Invoke {@link #isMultiValueConstraint(Class)} prior to calling this method to check whether a given constraint
	 * actually is a multi-value constraint.
	 *
	 * @param multiValueConstraint the multi-value constraint annotation from which to retrieve the contained constraints
	 * @param <A> the type of the annotation
	 * @return A list of constraint annotations, may be empty but never {@code null}.
	 */
	public <A extends Annotation> List<Annotation> getConstraintsFromMultiValueConstraint(A multiValueConstraint) {
		Annotation[] annotations = GetAnnotationAttribute.action(
				multiValueConstraint,
				"value",
				Annotation[].class
		);
		return Arrays.asList( annotations );
	}

	/**
	 * Checks whether the specified annotation is a valid constraint annotation. A constraint annotation has to
	 * fulfill the following conditions:
	 * <ul>
	 * <li>Must be annotated with {@link Constraint}
	 * <li>Define a message parameter</li>
	 * <li>Define a group parameter</li>
	 * <li>Define a payload parameter</li>
	 * </ul>
	 *
	 * @param annotationType The annotation type to test.
	 * @return {@code true} if the annotation fulfills the above conditions, {@code false} otherwise.
	 */
	public boolean isConstraintAnnotation(Class<? extends Annotation> annotationType) {
		// Note: we don't use isJdkAnnotation() here as it does more harm than good.

		if ( isBuiltinConstraint( annotationType ) ) {
			return true;
		}

		if ( annotationType.getAnnotation( Constraint.class ) == null ) {
			return false;
		}

		return externalConstraints.computeIfAbsent( annotationType, a -> {
			assertMessageParameterExists( a );
			assertGroupsParameterExists( a );
			assertPayloadParameterExists( a );
			assertValidationAppliesToParameterSetUpCorrectly( a );
			assertNoParameterStartsWithValid( a );

			return Boolean.TRUE;
		} );
	}

	private void assertNoParameterStartsWithValid(Class<? extends Annotation> annotationType) {
		final Method[] methods = GetDeclaredMethods.action( annotationType );
		for ( Method m : methods ) {
			if ( m.getName().startsWith( "valid" ) && !SUPPORTED_VALID_METHODS.contains( m.getName() ) ) {
				throw LOG.getConstraintParametersCannotStartWithValidException();
			}
		}
	}

	private void assertPayloadParameterExists(Class<? extends Annotation> annotationType) {
		try {
			final Method method = GetMethod.action( annotationType, PAYLOAD );
			if ( method == null ) {
				throw LOG.getConstraintWithoutMandatoryParameterException( PAYLOAD, annotationType.getName() );
			}
			Class<?>[] defaultPayload = (Class<?>[]) method.getDefaultValue();
			if ( defaultPayload == null || defaultPayload.length != 0 ) {
				throw LOG.getWrongDefaultValueForPayloadParameterException( annotationType.getName() );
			}
		}
		catch (ClassCastException e) {
			throw LOG.getWrongTypeForPayloadParameterException( annotationType.getName(), e );
		}
	}

	private void assertGroupsParameterExists(Class<? extends Annotation> annotationType) {
		try {
			final Method method = GetMethod.action( annotationType, GROUPS );
			if ( method == null ) {
				throw LOG.getConstraintWithoutMandatoryParameterException( GROUPS, annotationType.getName() );
			}
			Class<?>[] defaultGroups = (Class<?>[]) method.getDefaultValue();
			if ( defaultGroups == null || defaultGroups.length != 0 ) {
				throw LOG.getWrongDefaultValueForGroupsParameterException( annotationType.getName() );
			}
		}
		catch (ClassCastException e) {
			throw LOG.getWrongTypeForGroupsParameterException( annotationType.getName(), e );
		}
	}

	private void assertMessageParameterExists(Class<? extends Annotation> annotationType) {
		final Method method = GetMethod.action( annotationType, MESSAGE );
		if ( method == null ) {
			throw LOG.getConstraintWithoutMandatoryParameterException( MESSAGE, annotationType.getName() );
		}
		if ( method.getReturnType() != String.class ) {
			throw LOG.getWrongTypeForMessageParameterException( annotationType.getName() );
		}
	}

	private void assertValidationAppliesToParameterSetUpCorrectly(Class<? extends Annotation> annotationType) {
		boolean hasGenericValidators = !findValidatorDescriptors(
				annotationType,
				ValidationTarget.ANNOTATED_ELEMENT
		).isEmpty();
		boolean hasCrossParameterValidator = !findValidatorDescriptors(
				annotationType,
				ValidationTarget.PARAMETERS
		).isEmpty();
		final Method method = GetMethod.action( annotationType, VALIDATION_APPLIES_TO );

		if ( hasGenericValidators && hasCrossParameterValidator ) {
			if ( method == null ) {
				throw LOG.getGenericAndCrossParameterConstraintDoesNotDefineValidationAppliesToParameterException(
						annotationType
				);
			}
			if ( method.getReturnType() != ConstraintTarget.class ) {
				throw LOG.getValidationAppliesToParameterMustHaveReturnTypeConstraintTargetException( annotationType );
			}
			ConstraintTarget defaultValue = (ConstraintTarget) method.getDefaultValue();
			if ( defaultValue != ConstraintTarget.IMPLICIT ) {
				throw LOG.getValidationAppliesToParameterMustHaveDefaultValueImplicitException( annotationType );
			}
		}
		else if ( method != null ) {
			throw LOG.getValidationAppliesToParameterMustNotBeDefinedForNonGenericAndCrossParameterConstraintException(
					annotationType
			);
		}
	}

	public boolean isConstraintComposition(Class<? extends Annotation> annotationType) {
		return annotationType == ConstraintComposition.class;
	}

	public boolean isJdkAnnotation(Class<? extends Annotation> annotation) {
		Package pakkage = annotation.getPackage();
		return pakkage != null
				&& pakkage.getName() != null
				&& ( pakkage.getName().startsWith( "java." ) || pakkage.getName().startsWith( "jdk.internal" ) );
	}

	public void clear() {
		externalConstraints.clear();
		multiValueConstraints.clear();
	}

	private boolean isJodaTimeInClasspath() {
		if ( jodaTimeInClassPath == null ) {
			jodaTimeInClassPath = isClassPresent( JODA_TIME_CLASS_NAME );
		}
		return jodaTimeInClassPath.booleanValue();
	}

	private boolean isJavaMoneyInClasspath() {
		if ( javaMoneyInClasspath == null ) {
			javaMoneyInClasspath = isClassPresent( JAVA_MONEY_CLASS_NAME );
		}
		return javaMoneyInClasspath.booleanValue();
	}

	/**
	 * Returns the default validators for the given constraint type.
	 *
	 * @param annotationType The constraint annotation type.
	 * @return A list with the default validators as retrieved from
	 * {@link Constraint#validatedBy()} or the list of validators for
	 * built-in constraints.
	 */
	@SuppressWarnings("unchecked")
	protected abstract <A extends Annotation> List<ConstraintValidatorDescriptor<A>> getDefaultValidatorDescriptors(Class<A> annotationType);

	private static boolean isClassPresent(String className) {
		return IsClassPresent.action( className, ConstraintHelper.class.getClassLoader() );
	}

	private static class StaticConstraintHelper extends ConstraintHelper {

		@Immutable
		private final Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> enabledBuiltinConstraints;

		private StaticConstraintHelper() {
			this( new HashSet<>( Arrays.asList( BuiltinConstraint.values() ) ) );
		}

		private StaticConstraintHelper(Set<BuiltinConstraint> builtinConstraints) {
			this.enabledBuiltinConstraints = Collections.unmodifiableMap( resolve( builtinConstraints ) );
		}

		@SuppressWarnings("unchecked")
		@Override
		protected <A extends Annotation> List<ConstraintValidatorDescriptor<A>> getDefaultValidatorDescriptors(Class<A> annotationType) {
			//safe cause all CV for a given annotation A are CV<A, ?>
			final List<ConstraintValidatorDescriptor<A>> builtInValidators = (List<ConstraintValidatorDescriptor<A>>) enabledBuiltinConstraints
					.get( annotationType );

			if ( builtInValidators != null ) {
				return builtInValidators;
			}

			Class<? extends ConstraintValidator<A, ?>>[] validatedBy = (Class<? extends ConstraintValidator<A, ?>>[]) annotationType
					.getAnnotation( Constraint.class )
					.validatedBy();

			return Stream.of( validatedBy )
					.map( c -> ConstraintValidatorDescriptor.forClass( c, annotationType ) )
					.collect( Collectors.collectingAndThen( Collectors.toList(), CollectionHelper::toImmutableList ) );
		}
	}

	private static class DynamicConstraintHelper extends ConstraintHelper {

		@Immutable
		private final Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> enabledBuiltinConstraints;

		private DynamicConstraintHelper(Set<BuiltinConstraint> initialConstraints) {
			this.enabledBuiltinConstraints = new HashMap<>( resolve( initialConstraints ) );
		}

		@SuppressWarnings("unchecked")
		@Override
		protected <A extends Annotation> List<ConstraintValidatorDescriptor<A>> getDefaultValidatorDescriptors(Class<A> annotationType) {
			//safe cause all CV for a given annotation A are CV<A, ?>
			final List<ConstraintValidatorDescriptor<A>> builtInValidators = (List<ConstraintValidatorDescriptor<A>>) enabledBuiltinConstraints
					.get( annotationType );

			if ( builtInValidators != null ) {
				return builtInValidators;
			}
			else {
				// let's give it a try and see if we can find this constraint among the built-in ones:
				Set<BuiltinConstraint> builtinConstraints = BuiltinConstraint.resolve( Collections.singleton( annotationType.getName() ) );
				if ( !builtinConstraints.isEmpty() ) {
					Map<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> additionalDescriptors = resolve( builtinConstraints );
					enabledBuiltinConstraints.putAll( additionalDescriptors );
					return (List<ConstraintValidatorDescriptor<A>>) additionalDescriptors.get( annotationType );
				}
			}

			Class<? extends ConstraintValidator<A, ?>>[] validatedBy = (Class<? extends ConstraintValidator<A, ?>>[]) annotationType
					.getAnnotation( Constraint.class )
					.validatedBy();

			return Stream.of( validatedBy )
					.map( c -> ConstraintValidatorDescriptor.forClass( c, annotationType ) )
					.collect( Collectors.collectingAndThen( Collectors.toList(), CollectionHelper::toImmutableList ) );
		}
	}

	/**
	 * A type-safe wrapper around a concurrent map from constraint types to
	 * associated validator classes. The casts are safe as data is added through
	 * the typed API only.
	 *
	 * @author Gunnar Morling
	 */
	@SuppressWarnings("unchecked")
	private static class ValidatorDescriptorMap {

		private final ConcurrentMap<Class<? extends Annotation>, List<? extends ConstraintValidatorDescriptor<?>>> constraintValidatorDescriptors = new ConcurrentHashMap<>();

		private <A extends Annotation> void put(Class<A> annotationType, List<ConstraintValidatorDescriptor<A>> validatorDescriptors) {
			constraintValidatorDescriptors.put( annotationType, validatorDescriptors );
		}

		private <A extends Annotation> List<ConstraintValidatorDescriptor<A>> computeIfAbsent(
				Class<A> annotationType,
				Function<? super Class<A>, List<ConstraintValidatorDescriptor<A>>> mappingFunction
		) {
			return (List<ConstraintValidatorDescriptor<A>>) constraintValidatorDescriptors.computeIfAbsent(
					annotationType,
					(Function<? super Class<? extends Annotation>, ? extends List<? extends ConstraintValidatorDescriptor<?>>>) mappingFunction
			);
		}
	}
}
