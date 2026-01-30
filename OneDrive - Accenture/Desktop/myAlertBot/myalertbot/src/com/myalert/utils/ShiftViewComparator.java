package com.myalert.utils;

import java.util.Comparator;

import com.myalert.model.ShiftView;

public class ShiftViewComparator implements Comparator<ShiftView>{

	@Override
	public int compare(ShiftView o1, ShiftView o2) {

		int diff = 0;

		if(o1.getAssignmentGroup().equalsIgnoreCase(o2.getAssignmentGroup())){

			if(o1.getCriticalTicketCount() == o2.getCriticalTicketCount()){

				if(o1.getNormalTicketCount()== o2.getNormalTicketCount()){

					diff = o1.getAssignee().compareToIgnoreCase(o2.getAssignee());
				}else{

					diff = o1.getNormalTicketCount() - o2.getNormalTicketCount();
				}
			}else{

				diff =  o1.getCriticalTicketCount() - o2.getCriticalTicketCount();
			}
		}else{

			diff = o1.getAssignmentGroup().compareToIgnoreCase(o2.getAssignmentGroup());
		}
		return diff;
	}
}
