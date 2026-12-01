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
                        from: "ananas",
                        to: "abrikos",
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
        }
]