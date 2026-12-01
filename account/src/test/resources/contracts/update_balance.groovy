package contracts

import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            description 'Successful update balance'
            name 'balance_account_success'

            request {
                method PUT()
                headers {
                    contentType(applicationJson())
                }
                url '/accounts/balance'
                body(
                        login: "login",
                        delta: 100,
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
            description 'Failed update balance'
            name 'balance_account_fail'

            request {
                method PUT()
                headers {
                    contentType(applicationJson())
                }
                url '/accounts/balance'
                body(
                        login: "login",
                        delta: -1000,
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