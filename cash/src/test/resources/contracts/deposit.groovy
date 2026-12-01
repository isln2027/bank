package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description 'Deposit test'
    name 'deposit'

    request {
        method POST()
        headers {
            contentType(applicationJson())
        }
        url '/'
        body(
                login: "a_nanas",
                amount: 100,
                action: 'DEPOSIT'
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
    }
}