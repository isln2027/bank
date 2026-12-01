package contracts

import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            description 'Withdraw test'
            name 'withdraw'

            request {
                method POST()
                headers {
                    contentType(applicationJson())
                }
                url '/'
                body(
                        login: "a_nanas",
                        amount: 100,
                        action: 'WITHDRAW'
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
        },
        Contract.make {
            description 'Withdraw fail test'
            name 'withdraw_fail'

            request {
                method POST()
                headers {
                    contentType(applicationJson())
                }
                url '/'
                body(
                        login: "a_nanas",
                        amount: 1000,
                        action: 'WITHDRAW'
                )
//        headers {
//            header 'Authorization', value(
//                    consumer(regex('Bearer\\s+.+')),
//                    producer('Bearer test-token')
//            )
//        }
            }

            response {
                status 422
            }
        }
]