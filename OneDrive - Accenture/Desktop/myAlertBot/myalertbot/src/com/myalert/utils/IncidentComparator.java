package com.myalert.utils;

import java.util.Comparator;

import com.myalert.model.Incident;

public class IncidentComparator implements Comparator<Incident>{

	@Override
	public int compare(Incident inc0, Incident inc1) {

		int diff = 0;

		if(inc0.getPriority().equalsIgnoreCase(inc1.getPriority())){

			diff = inc0.getRemainingMinutes() - inc1.getRemainingMinutes();
		}else{

			diff = inc0.getPriority().compareToIgnoreCase(inc1.getPriority());
		}

		return diff;

	}

}
