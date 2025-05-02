package org.d3ifcool.medisgosh.model

import org.d3ifcool.medisgosh.util.ResponseStatus

data class BaseResponse<T>(
    val status: ResponseStatus,
    val data: T? = null,
)