package app.threedollars.manager.feature.home

import app.threedollars.common.Resource
import app.threedollars.domain.dto.AddressDto
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeAddressTest {

    @Test
    fun `TH1688_TC1_서버가_주소를_내려주면_fullAddress를_그대로_보여준다`() {
        val result = Resource.Success(data = AddressDto(fullAddress = "서울특별시 강남구 역삼동 858"), code = "200")

        val address = HomeAddress.from(result)

        assertEquals(HomeAddress.Found("서울특별시 강남구 역삼동 858"), address)
    }

    @Test
    fun `TH1688_TC3_주소가_없는_위치면_알_수_없는_위치로_보여준다`() {
        val result = Resource.Success(data = AddressDto(fullAddress = ""), code = "200")

        val address = HomeAddress.from(result)

        assertEquals(HomeAddress.Unknown, address)
    }

    @Test
    fun `TH1688_TC3_주소가_공백뿐이면_알_수_없는_위치로_보여준다`() {
        val result = Resource.Success(data = AddressDto(fullAddress = "  "), code = "200")

        val address = HomeAddress.from(result)

        assertEquals(HomeAddress.Unknown, address)
    }

    @Test
    fun `TH1688_TC3_서버_오류면_알_수_없는_위치로_보여준다`() {
        val result = Resource.Error<AddressDto>(errorMessage = "일시적인 문제가 발생했어요", code = "500")

        val address = HomeAddress.from(result)

        assertEquals(HomeAddress.Unknown, address)
    }
}
