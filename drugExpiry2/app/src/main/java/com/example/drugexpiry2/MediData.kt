package com.example.drugexpiry2

data class MediData(val medicineName:String="",
                    val batchnumber:String="",
                    val quantity:Int=0,
                    val expiryDate:String="",
                    var status :String="Blue"){

}
