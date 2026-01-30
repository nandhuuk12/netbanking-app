package com.myalert.model;

import lombok.Data;

@Data
public class DescriptionLookup implements Comparable<DescriptionLookup> {

    private String description;


    @Override
    public int compareTo(DescriptionLookup descriptionLookup) {

        int diff = 0;

        if(!description.equalsIgnoreCase(descriptionLookup.getDescription())){

            if(!descriptionLookup.getDescription().toLowerCase().contains(description.toLowerCase())){

                diff = -1;
            }
        }

        return diff;
    }
}
