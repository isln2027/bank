package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description 'Get account by login'
    name 'get_account_by_login'

    request {
        method GET()
        url '/accounts/a_nanas'
        headers {
            contentType(applicationJson())
            header 'Authorization', value(
                    consumer(regex('Bearer\\s+.+')),
                    producer('Bearer test-token')
            )
        }
    }

    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body(
                id: 123,
                login: 'a_nanas',
                firstName: 'Ананасий',
                secondName: 'Абрикосов',
                balance: 10000
        )
    }
}