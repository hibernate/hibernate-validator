package org.hibernate.validator.test.internal.engine.traversableresolver;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertNoViolations;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.annotation.ElementType;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import jakarta.validation.Configuration;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.TraversableResolver;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotNull;

import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.constraints.ScriptAssert;
import org.hibernate.validator.testutil.DummyTraversableResolver;
import org.hibernate.validator.testutil.TestForIssue;
import org.hibernate.validator.testutils.ValidatorUtil;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * @author Hardy Ferentschik
 */
public class TraversableResolverTest {

	@Test
	@TestForIssue(jiraKey = "HV-524")
	public void testClassConstraintsAreNotCallingTraversableResolver() {
		Configuration<HibernateValidatorConfiguration> config = ValidatorUtil.getConfiguration();
		config.traversableResolver( new ExceptionThrowingTraversableResolver() );
		Validator validator = config.buildValidatorFactory().getValidator();
		Set<ConstraintViolation<Bar>> violations = validator.validate( new Bar() );

		assertNoViolations( violations );
	}

	@ParameterizedTest
	@ValueSource(booleans = { false, true })
	public void resolverCanExcludeOneListElementByItsPath(boolean cacheEnabled) {
		var configuration = ValidatorUtil.getConfiguration().enableTraversableResolverResultCache( cacheEnabled );
		configuration.traversableResolver( new DummyTraversableResolver() {
			@Override
			public boolean isReachable(Object bean, Path.Node property, Class<?> rootType, Path pathToBean, ElementType elementType) {
				return !( bean instanceof Item ) || !"items[1]".equals( pathToBean.toString() );
			}
		} );

		try ( var factory = configuration.buildValidatorFactory() ) {
			var violations = factory.getValidator().validate( new Items() );
			assertEquals( List.of( "items[0].name" ), violations.stream().map( violation -> violation.getPropertyPath().toString() ).toList() );
		}
	}

	private static class Items {
		List<@Valid Item> items = List.of( new Item(), new Item() );
	}

	private static class Item {
		@NotNull
		String name;
	}

	@ScriptAssert(lang = "groovy", script = "return true;")
	private static class Foo {
	}

	private static class Bar {
		@Valid
		private List<Foo> foos = Arrays.asList( new Foo(), new Foo() );
	}


	public static class ExceptionThrowingTraversableResolver implements TraversableResolver {
		@Override
		public boolean isReachable(Object traversableObject,
				Path.Node traversableProperty,
				Class<?> rootBeanType,
				Path pathToTraversableObject,
				ElementType elementType) {

			if ( ElementType.TYPE.equals( elementType ) ) {
				throw new IllegalArgumentException( "ElementType.TYPE is not allowed as argument type" );
			}

			return true;
		}

		@Override
		public boolean isCascadable(Object traversableObject,
				Path.Node traversableProperty,
				Class<?> rootBeanType,
				Path pathToTraversableObject,
				ElementType elementType) {

			if ( ElementType.TYPE.equals( elementType ) ) {
				throw new IllegalArgumentException( "ElementType.TYPE is not allowed as argument type" );
			}

			return true;
		}
	}
}
