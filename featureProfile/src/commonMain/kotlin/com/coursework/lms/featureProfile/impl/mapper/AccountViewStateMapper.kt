package com.coursework.lms.featureProfile.impl.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.user.model.Account
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureProfile.api.AccountViewState
import lms.featureprofile.generated.resources.role_admin
import lms.featureprofile.generated.resources.role_student
import lms.featureprofile.generated.resources.role_teacher
import lms.featureprofile.generated.resources.Res.string as Strings

internal class AccountViewStateMapper : Mapper<Account, AccountViewState> {

    override fun map(from: Account): AccountViewState {
        return AccountViewState(
            name = from.fullName,
            email = from.email,
            role = StringValue.StringResource(
                when (from.role) {
                    UserType.Student -> Strings.role_student
                    UserType.Teacher -> Strings.role_teacher
                    UserType.Admin -> Strings.role_admin
                }
            ),
        )
    }
}
