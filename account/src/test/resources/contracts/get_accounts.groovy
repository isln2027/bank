package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description 'Get public account data'
    name 'get_accounts'

    request {
        method GET()
        url '/accounts'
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
                [
                        [
                                id        : 123,
                                login     : 'a_nanas',
                                firstName : 'Ананасий',
                                secondName: 'Абрикосов'
                        ],
                        [
                                id        : 456,
                                login     : 'm_andarin',
                                firstName : 'Апельсиний',
                                secondName: 'Мандаринов'
                        ]
                ]
        )
    }
}