package org.hibernate.validator.test.internal.engine.valueextraction;

import static org.hibernate.validator.testutil.ConstraintViolationAssert.assertThat;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.pathWith;
import static org.hibernate.validator.testutil.ConstraintViolationAssert.violationOf;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.valueextraction.ExtractedValue;
import jakarta.validation.valueextraction.ValueExtractor;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class TransparentNestedContainerPathTest {
	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	public static void setUp() {
		factory = Validation.byDefaultProvider().configure().addValueExtractor( new PairExtractor() ).buildValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	public static void tearDown() {
		factory.close();
	}

	@Test
	public void listIndexIsLocalToEachNestedList() {
		class Root {
			final Pair<List<@Valid Item>> items = new Pair<>( List.of( new Item( "a" ), new Item( "b" ) ), List.of( new Item( null ) ) );
		}
		assertThat( validator.validate( new Root() ) ).containsOnlyViolations(
				violationOf( NotNull.class ).withPropertyPath( pathWith().property( "items" ).property( "name", true, null, 0, List.class, 0 ) )
		);
	}

	@Test
	public void mapKeyIsLocalToEachNestedMap() {
		class Root {
			final Pair<Map<String, @Valid Item>> items = new Pair<>( Map.of( "first", new Item( "a" ) ), Map.of( "second", new Item( null ) ) );
		}
		assertThat( validator.validate( new Root() ) ).containsOnlyViolations(
				violationOf( NotNull.class ).withPropertyPath( pathWith().property( "items" ).property( "name", true, "second", null, Map.class, 1 ) )
		);
	}

	@Test
	public void directContainerElementConstraintUsesOnlyItsNestedListIndex() {
		class Root {
			final Pair<List<@NotNull String>> items = new Pair<>( List.of( "a", "b" ), Collections.singletonList( null ) );
		}
		assertThat( validator.validate( new Root() ) ).containsOnlyViolations(
				violationOf( NotNull.class ).withPropertyPath( pathWith().property( "items" )
						.containerElement( "<list element>", true, null, 0, List.class, 0 ) )
		);
	}

	@Test
	public void plainCallbackPreservesEnclosingMapKeyAndListIndex() {
		class Root {
			final Map<String, List<Pair<List<@Valid Item>>>> items = Map.of( "group", List.of(
					new Pair<>( List.of( new Item( "a" ), new Item( "b" ) ), List.of( new Item( null ) ) ) ) );
		}
		assertThat( validator.validate( new Root() ) ).containsOnlyViolations(
				violationOf( NotNull.class ).withPropertyPath( pathWith().property( "items" )
						.containerElement( "<map value>", true, "group", null, Map.class, 1 )
						.containerElement( "<list element>", true, null, 0, List.class, 0 )
						.property( "name", true, null, 0, List.class, 0 ) )
		);
	}

	private record Item(@NotNull String name) {
	}

	private record Pair<T>(T first, T second) {
	}

	private static class PairExtractor implements ValueExtractor<Pair<@ExtractedValue ?>> {
		@Override
		public void extractValues(Pair<?> pair, ValueReceiver receiver) {
			receiver.value( null, pair.first() );
			receiver.value( null, pair.second() );
		}
	}
}
