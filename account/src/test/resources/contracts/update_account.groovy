package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description 'Update account'
    name 'update_account'

    request {
        method PUT()
        headers {
            contentType(applicationJson())
        }
        url '/accounts'
        body(
                login: "a_nanas",
                firstName: 'Арбузий',
                secondName: 'Абрикосович'
        )
//        headers {
//            header 'Authorization', value(
//                    consumer(regex('Bearer\\s+.+')),
//                    producer('Bearer test-token')
//            )
//        }
    }

    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body(
                id: 123,
                login: 'a_nanas',
                firstName: 'Арбузий',
                secondName: 'Абрикосович',
                balance: 10000)
    }
}