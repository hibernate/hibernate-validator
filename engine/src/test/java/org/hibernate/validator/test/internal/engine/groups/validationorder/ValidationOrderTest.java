package org.hibernate.validator.test.internal.engine.groups.validationorder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.GroupDefinitionException;
import jakarta.validation.groups.Default;

import org.hibernate.validator.internal.engine.groups.Group;
import org.hibernate.validator.internal.engine.groups.Sequence;
import org.hibernate.validator.internal.engine.groups.ValidationOrder;

import org.junit.jupiter.api.Test;

/**
 * @author Hardy Ferentschik
 */
public class ValidationOrderTest {

	@Test
	public void testOrderOwnsUnmodifiableLists() {
		List<Group> groups = new ArrayList<>( List.of( Group.DEFAULT_GROUP ) );
		List<Sequence> sequences = new ArrayList<>( List.of( Sequence.DEFAULT ) );
		ValidationOrder order = new ValidationOrder( groups, sequences );

		groups.clear();
		sequences.clear();
		assertThat( order.groups() ).containsExactly( Group.DEFAULT_GROUP );
		assertThat( order.sequences() ).containsExactly( Sequence.DEFAULT );
		assertThatThrownBy( () -> order.groups().clear() ).isInstanceOf( UnsupportedOperationException.class );
		assertThatThrownBy( () -> order.sequences().clear() ).isInstanceOf( UnsupportedOperationException.class );
	}

	@Test
	public void testOrderRequiresNonNullLists() {
		assertThatThrownBy( () -> new ValidationOrder( null, List.of() ) ).isInstanceOf( NullPointerException.class );
		assertThatThrownBy( () -> new ValidationOrder( List.of(), null ) ).isInstanceOf( NullPointerException.class );
	}

	@Test
	public void testAssertDefaultGroupSequenceIsExpandableWithDefaultAtEndOfSequence() {
		// create a dummy sequence
		Group a = new Group( GroupA.class );
		Group b = new Group( GroupB.class );
		Group c = new Group( GroupC.class );
		Group defaultGroup = Group.DEFAULT_GROUP;

		List<Group> sequence = new ArrayList<Group>();
		sequence.add( a );
		sequence.add( b );
		sequence.add( c );
		sequence.add( defaultGroup );

		ValidationOrder chain = new ValidationOrder( List.of(), List.of( new Sequence( TestSequence.class, sequence ) ) );

		// create test default sequence
		List<Class<?>> defaultSequence = new ArrayList<Class<?>>();
		defaultSequence.add( Default.class );
		defaultSequence.add( GroupA.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );

		defaultSequence.clear();
		defaultSequence.add( GroupA.class );
		defaultSequence.add( Default.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );

		defaultSequence.clear();
		defaultSequence.add( Default.class );
		defaultSequence.add( GroupC.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );

		defaultSequence.clear();
		defaultSequence.add( GroupC.class );
		defaultSequence.add( Default.class );
		chain.assertDefaultGroupSequenceIsExpandable( defaultSequence );
	}


	@Test
	public void testAssertDefaultGroupSequenceIsExpandableWithDefaultAtBeginningOfSequence() {
		// create a dummy sequence
		Group a = new Group( GroupA.class );
		Group b = new Group( GroupB.class );
		Group c = new Group( GroupC.class );
		Group defaultGroup = Group.DEFAULT_GROUP;

		List<Group> sequence = new ArrayList<Group>();
		sequence.add( defaultGroup );
		sequence.add( a );
		sequence.add( b );
		sequence.add( c );

		ValidationOrder chain = new ValidationOrder( List.of(), List.of( new Sequence( TestSequence.class, sequence ) ) );

		// create test default sequence
		List<Class<?>> defaultSequence = new ArrayList<Class<?>>();
		defaultSequence.add( Default.class );
		defaultSequence.add( GroupA.class );
		chain.assertDefaultGroupSequenceIsExpandable( defaultSequence );


		defaultSequence.clear();
		defaultSequence.add( GroupA.class );
		defaultSequence.add( Default.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );

		defaultSequence.clear();
		defaultSequence.add( Default.class );
		defaultSequence.add( GroupC.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );

		defaultSequence.clear();
		defaultSequence.add( GroupC.class );
		defaultSequence.add( Default.class );
		assertThatThrownBy( () -> chain.assertDefaultGroupSequenceIsExpandable( defaultSequence ) )
				.isInstanceOf( GroupDefinitionException.class );
	}
}

interface GroupC {
}
