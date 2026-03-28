package com.example.emergencyqr

import androidx.lifecycle.ViewModel

class MedicalViewModel : ViewModel() {

var name = ""
var dob = ""
var gender = 0
var blood = 0
var diseases = ""
var chronic = ""
var allergies = ""
var medications = ""
var mental = ""
var disability = ""
var contact1 = ""
var relation1 = ""
var contact2 = ""
var relation2 = ""


var lastRecordJson: String? = null
var lastSystemId: String? = null

var lastUpdatedTime: Long? = null


val lastUpdated: Long
    get() = lastUpdatedTime ?: 0L
}