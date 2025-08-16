package com.example.minicrmapp.data.api

import retrofit2.http.GET

interface ApiService {
    @GET("9a47b2c9fb98f0d560dc5128488cb8a0")
    suspend fun getRandomCompany(): RandomApiResponse
}

data class RandomApiResponse(
    val results: List<CompanyResponse>
    // 'info' can be added if needed, otherwise ignore
)

data class CompanyResponse(
    val id: Long,
    val uid: String,
    val business_name: String,
    val suffix: String,
    val industry: String,
    val catch_phrase: String,
    val buzzword: String,
    val bs_company_statement: String,
    val employee_identification_number: String,
    val duns_number: String,
    val logo: String,
    val type: String,
    val phone_number: String,
    val fax_number: String,
    val sic_code: String,
    val sic_description: String,
    val year_founded: Int,
    val annual_revenue: String,
    val employee_count: Int,
    val market_cap: String,
    val name: String,
    val ceo: String,
    val url: String,
    val mission_statement: String
) 