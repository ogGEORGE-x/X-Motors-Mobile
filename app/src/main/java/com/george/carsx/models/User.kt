package com.george.carsx.models

class User {
    var jina: String = ""
    var email: String = ""
    var password: String = ""
    var confirmPassword: String = ""
    var userid: String = ""
    var profileImageUrl: String = ""

    constructor() // Required for Firebase

    constructor(jina: String, email: String, password: String, confirmPassword: String, userid: String, profileImageUrl: String = "") {
        this.jina = jina
        this.email = email
        this.password = password
        this.confirmPassword = confirmPassword
        this.userid = userid
        this.profileImageUrl = profileImageUrl
    }
}
