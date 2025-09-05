package com.aahar.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AddRestDTO {

    private String restaurantName;
    private String restaurantDescription;
    private boolean isVeg;
    private double avgCost;
    private boolean isOnline;
    private String phoneNo;
    private String address1;
    private String address2;
    private String address3;
    private String city;
    private String state;
    private String pinCode;
    private double latitude;
    private double longitude;
}
