package com.test.nextdrive

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo


@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null,
    @ColumnInfo(name = "email")
    var email: String,
    @ColumnInfo(name = "password")
    var password: String,
    @ColumnInfo(name = "firstName")
    var firstName: String,
    @ColumnInfo(name = "lastName")
    var lastName: String,
    @ColumnInfo(name = "middleName")
    var middleName: String,
    @ColumnInfo(name = "birthday")
    var birthday: String,
    @ColumnInfo(name = "gender")
    var gender: String,
    @ColumnInfo(name = "profilePhotoUri")
    var profilePhotoUri: String?,
    @ColumnInfo(name = "driverLicenseNumber")
    var driverLicenseNumber: String,
    @ColumnInfo(name = "licenseIssueDate")
    var licenseIssueDate: String,
    @ColumnInfo(name = "driverLicensePhotoUri")
    var driverLicensePhotoUri: String?,
    @ColumnInfo(name = "passportPhotoUri")
    var passportPhotoUri: String?
)