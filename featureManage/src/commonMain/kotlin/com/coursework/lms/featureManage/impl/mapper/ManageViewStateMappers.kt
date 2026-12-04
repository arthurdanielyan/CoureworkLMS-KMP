package com.coursework.lms.featureManage.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.core.utils.ParameterizedMapper
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.featureManage.api.TeacherEmailItemViewState
import com.coursework.lms.featureManage.api.UserItemViewState
import lms.featuremanage.generated.resources.not_registered
import lms.featuremanage.generated.resources.Res.string as Strings

internal class UserItemViewStateMapper :
    ParameterizedMapper<UserSummary, UserItemViewStateMapper.Params, UserItemViewState> {

    data class Params(
        val currentUserId: Long?,
    )

    override fun map(from: UserSummary, params: Params): UserItemViewState {
        return UserItemViewState(
            id = from.id,
            name = from.fullName,
            email = from.email,
            role = from.role,
            isSelf = from.id == params.currentUserId,
        )
    }
}

internal class TeacherEmailItemViewStateMapper : Mapper<TeacherEmail, TeacherEmailItemViewState> {

    override fun map(from: TeacherEmail): TeacherEmailItemViewState {
        return TeacherEmailItemViewState(
            id = from.id,
            email = from.email,
            account = from.account?.let { StringValue.RawString(it.fullName) }
                ?: StringValue.StringResource(Strings.not_registered),
        )
    }
}
