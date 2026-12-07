package org.hibernate.validator.internal.engine.groups;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.GroupDefinitionException;

import org.hibernate.validator.internal.util.logging.Log;
import org.hibernate.validator.internal.util.logging.LoggerFactory;

/**
 * The resolved groups and sequences for a validation call.
 *
 * @param groups ordinary groups in traversal order, excluding sequence members
 * @param sequences unique named sequences in traversal order
 * @author Hardy Ferentschik
 * @author Guillaume Smet
 */
public record ValidationOrder(List<Group> groups, List<Sequence> sequences) {

	private static final Log LOG = LoggerFactory.make( MethodHandles.lookup() );

	public static final ValidationOrder DEFAULT_GROUP = new ValidationOrder( List.of( Group.DEFAULT_GROUP ), List.of() );

	public ValidationOrder {
		groups = List.copyOf( groups );
		sequences = List.copyOf( sequences );
	}

	/**
	 * Asserts that the default group sequence of the validated bean can be expanded into the sequences which needs to
	 * be validated.
	 *
	 * @param defaultGroupSequence the default group sequence of the bean currently validated
	 *
	 * @throws jakarta.validation.GroupDefinitionException in case {@code defaultGroupSequence} cannot be expanded into one of the group sequences
	 * which need to be validated
	 */
	public void assertDefaultGroupSequenceIsExpandable(List<Class<?>> defaultGroupSequence)
			throws GroupDefinitionException {
		for ( int i = 0; i < sequences.size(); i++ ) {
			List<Group> sequenceGroups = sequences.get( i ).getComposingGroups();
			int defaultGroupIndex = sequenceGroups.indexOf( Group.DEFAULT_GROUP );
			if ( defaultGroupIndex != -1 ) {
				List<Group> defaultGroupList = buildTempGroupList( defaultGroupSequence );
				ensureDefaultGroupSequenceIsExpandable( sequenceGroups, defaultGroupList, defaultGroupIndex );
			}
		}
	}

	private void ensureDefaultGroupSequenceIsExpandable(List<Group> groupList, List<Group> defaultGroupList, int defaultGroupIndex) {
		for ( int i = 0; i < defaultGroupList.size(); i++ ) {
			Group group = defaultGroupList.get( i );
			if ( Group.DEFAULT_GROUP.equals( group ) ) {
				continue; // we don't have to consider the default group since it is the one we want to replace
			}
			int index = groupList.indexOf( group ); // check whether the sequence contains group of the default group sequence
			if ( index == -1 ) {
				continue; // if the group is not in the sequence we can continue
			}

			if ( ( i == 0 && index == defaultGroupIndex - 1 ) || ( i == defaultGroupList.size() - 1 && index == defaultGroupIndex + 1 ) ) {
				// if we are at the beginning or end of he defaultGroupSequence and the matches are either directly before resp after we can continue as well,
				// since we basically have two groups
				continue;
			}
			throw LOG.getUnableToExpandDefaultGroupListException( defaultGroupList, groupList );
		}
	}

	private List<Group> buildTempGroupList(List<Class<?>> defaultGroupSequence) {
		int size = defaultGroupSequence.size();
		List<Group> groups = new ArrayList<>( size );
		for ( int i = 0; i < size; i++ ) {
			groups.add( new Group( defaultGroupSequence.get( i ) ) );
		}
		return groups;
	}
}
