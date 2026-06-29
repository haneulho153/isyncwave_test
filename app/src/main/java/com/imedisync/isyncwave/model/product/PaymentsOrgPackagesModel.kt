package com.imedisync.isyncwave.model.product

import com.imedisync.isyncwave.model.BaseModel
import lombok.Data
import lombok.EqualsAndHashCode
import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@Data
@EqualsAndHashCode(callSuper = false)
@JsonIgnoreProperties(ignoreUnknown = true)
class PaymentsOrgPackagesModel() {

    var id: Int? = null
    var appearanceName: String? = null
    var isDefault = false
    var packageType: String? = null
    var expiresOn: Int? = null
    var availableNumberOfTimes: Int? = null
    var price: ArrayList<PriceModel>? = null
    var products: ArrayList<ProductsModel>? = null
    var checked = false // check상태 저장
    var active = true // active상태 저장


    class PriceModel() {
        var name: String? = null
        var defaultPrice: String? = null
        var undefinedPrice: String? = null
    }

    class ProductsModel() {
        var id: String? = null
        var code: String? = null
        var undefinedPrice: String? = null

        override fun toString(): String {
            return "ProductsModel(id=$id, code=$code)"
        }
    }


}