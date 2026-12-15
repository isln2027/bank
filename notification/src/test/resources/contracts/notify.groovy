package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description 'Notification test'
    name 'notify'

    request {
        method POST()
        headers {
            contentType(applicationJson())
            header 'Authorization', value(
                    consumer(regex('Bearer\\s+.+')),
                    producer('Bearer test-token')
            )
        }
        url '/notify'
        body(
                recipient: "Васян",
                eventType: "TRANSFER",
                message: 'на пиво'
        )
    }

    response {
        status OK()
    }
}