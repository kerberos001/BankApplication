import json

collection = {
  "info":{
    "name":"BankApplication",
    "description":"Bank microservices Rest api",
    "shema":"https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
  },
  "variable":[
    {
      "key":"clientUrl",
      "value":"http://localhost:8001"
    },
    {
      "key":"accountUrl",
      "value":"http://localhost:8000"
    },
    {
      "key":"clientId",
      "value":"4"
    },
    {
      "key":"accountId",
      "value":"1"
    },
    {
      "key":"transactionId",
      "value":"1"
    },
    {
      "key":"startDate",
      "value":"2026-12-23"
    },
    {
      "key":"endDate",
      "value":"2026-12-23"
    },
  ],
  "item":[]
}

def request(name, method, url, data=None):
  item= {
    "name":name,
    "request":{
      "method":method,
      "header":[],
      "url":url
    },
  }
  if data is not None:
    item["request"]["header"] = [
      {
        "key":"Content-Type",
        "value":"application/json",
      }
    ]
    item["request"]["body"]= {
      "mode":"raw",
      "raw":json.dumps(data, indent=4),
      "options":{
        "raw":{
          "language":"json",
        },
      },
    }
  return item

def crud(name, url, id_key, data, partial):
  detail= url+"/{{+ id_key  +}}"
  return {
    "name":name,
    "item":[
      request("Get all","GET", url),
      request("Get by ID","GET", detail),
      request("Create","POST", url, data),
      request("Update","PUT", detail, data),
      request("Partial update","PATCH", detail, partial),
      request("Delete","DELETE", detail)
    ],
  }

#CLIENT
client = {
  "dni":"1712345678",
  "name":"Jose Lema",
  "password":"1234",
  "gender":"Male",
  "age":35,
  "address":"Quito",
  "phone":"0991234567",
  "active":True
}

collection["item"].append(
  crud(
    "Client",
    "{{clientUrl}}/api/clients",
    "clientId",
    client,
    {"active":False}
  )
)

#ACCOUNT
account = {
  "number":"478760",
  "type":"savings",
  "initialAmount":2000.0,
  "active":True,
  "clientId":"{{cleintId}}",
}

collection["item"].append(
  crud(
    "Account",
    "{{accountUrl}}/api/accounts",
    "accountId",
    account,
    {"active":False}
  )
)

#TRANSACTION

transaction = {
  "date":"{{startDate}}",
  "type":"withdrawal",
  "amount":-575.0,
  "accountId":"{{accountId}}"
}
transactions = crud(
  "Transaction",
  "{{accountUrl}}/api/transactions",
  "transactionId",
  transaction,
  {"amount":-200.0}
)

#BANK STATEMENT REPORT
report_url = (
  "{{accountUrl}}/api/transactions"
  "/clients/{{clientId}}/report"
  "?dateTransactionStart={{startDate}}"
  "&dateTransactionEnd={{endDate}}"
)
transactions["item"].append(request("Bank statement report","GET", report_url))
collection["item"].append(transactions)

#GENERATE POSTMAN COLLECTION

with open("collection_bank_postman.json","w") as file:
  json.dump(collection, file, indent=4)
  total=sum(
    len(folder["item"])
    for folder in collection["item"]
  )
  print("Postman collection generated successfully")
  print("Total requests:", total)
