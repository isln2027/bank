package contracts

import org.springframework.cloud.contract.spec.Contract

[
        Contract.make {
            description 'Transfer test'
            name 'transfer'

            request {
                method POST()
                headers {
                    contentType(applicationJson())
                }
                url '/'
                body(
                        from: 1,
                        to: 2,
                        amount: '100'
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
                        id: 1,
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