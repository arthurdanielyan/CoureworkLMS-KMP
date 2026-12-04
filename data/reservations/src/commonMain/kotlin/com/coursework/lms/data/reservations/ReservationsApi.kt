package com.coursework.lms.data.reservations

import com.coursework.lms.data.common.response.PageResponse
import com.coursework.lms.data.reservations.response.ReservationResponse
import com.coursework.lms.data.reservations.response.ReserveRequest
import com.coursework.lms.data.reservations.response.WaitlistEntryResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class ReservationsApi(
    private val httpClient: HttpClient,
) {

    suspend fun getMyReservations(statuses: List<String>, page: Int, size: Int): PageResponse<ReservationResponse> {
        return httpClient.get("/api/v1/reservations/mine") {
            statuses.forEach { parameter("status", it) }
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun reserveBook(bookId: Long, request: ReserveRequest): ReservationResponse {
        return httpClient.post("/api/v1/books/$bookId/reservations") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun cancelReservation(reservationId: Long): ReservationResponse {
        return httpClient.post("/api/v1/reservations/$reservationId/cancel").body()
    }

    suspend fun getMyWaitlist(page: Int, size: Int): PageResponse<WaitlistEntryResponse> {
        return httpClient.get("/api/v1/waitlist/mine") {
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun joinWaitlist(bookId: Long): WaitlistEntryResponse {
        return httpClient.post("/api/v1/books/$bookId/waitlist").body()
    }

    suspend fun leaveWaitlist(bookId: Long) {
        httpClient.delete("/api/v1/books/$bookId/waitlist")
    }

    suspend fun getAllReservations(
        statuses: List<String>,
        overdueOnly: Boolean,
        page: Int,
        size: Int,
    ): PageResponse<ReservationResponse> {
        return httpClient.get("/api/v1/reservations") {
            statuses.forEach { parameter("status", it) }
            if (overdueOnly) parameter("overdue", true)
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun handOver(reservationId: Long): ReservationResponse {
        return httpClient.post("/api/v1/reservations/$reservationId/hand-over").body()
    }

    suspend fun markReturned(reservationId: Long): ReservationResponse {
        return httpClient.post("/api/v1/reservations/$reservationId/return").body()
    }
}
