import json
import urllib.request
import urllib.error
from datetime import date

CLIENT_URL = "http://localhost:8001"
ACCOUNT_URL = "http://localhost:8000"

today = date.today().isoformat()


def request(method, url, data=None):
  body = None
  if data is not None:
    body= json.dumps(data).encode()
  req = urllib.request.Request(url, data=body, headers={"Content-Type":"application/json"}, method=method)
  try:
    with urllib.request.urlopen(req) as response:
      content = response.read().decode()
      print("\n", method, url)
      print("HTTP:", response.status)

      if content:
        result= json.loads(content)
        print(json.dumps(result, indent=4))
        return result
  except urllib.error.HTTPError as error:
    print("HTTP:",error.code)
    print(error.read().decode())
    raise

#CREATE CLIENT

client = request(
  "POST",
    CLIENT_URL+"/api/clients",
    {
      "dni":"1712345678",
      "name":"Jose Lema",
      "password":"1234",
      "gender":"Male",
      "age":35,
      "address":"Quito",
      "phone":"0991234567",
      "active":True
    }
)
client_id = client["id"]

#CREATE ACCOUNT

account= request(
  "POST",
  ACCOUNT_URL+"/api/accounts",
  {
    "number":"178759",
    "type":"savings",
    "initialAmount":2000.0,
    "isActive":True,
    "clientId":client_id
  }
)
account_id = account["id"]

#WITHDRAWAL RECORD

withdrawal = request(
  "POST",
  ACCOUNT_URL+"/api/transactions",
  {
    "date":today,
    "type":"withdrawal",
    "amount":-575.0,
    "accountId":account_id
  }
)

assert withdrawal["balance"] == 1425.0

#DEPOSIT RECORD

deposit = request(
  "POST",
  ACCOUNT_URL+"/api/transactions",
  {
    "date":today,
    "type":"deposit",
    "amount":100.0,
    "accountId":account_id
  }
)

assert deposit["balance"] == 1525.0

#VALIDATE INSUFFICIENT BALANCE

try:
  request(
    "POST",
    ACCOUNT_URL+"/api/transactions",
    {
      "date":today,
      "type":"withdrawal",
      "amount":-3000.0,
      "accountId":account_id
    }
  )

  raise AssertionError("Se esperaba HTTP 400")
except urllib.error.HTTPError as error:
  assert error.code == 400

#GENERATE BANK REPORT
report = request(
  "GET",
  ACCOUNT_URL+f"/api/transactions/clients/{client_id}/report"
  +f"?dateTransactionStart={today}"
  +f"&dateTransactionEnd={today}"
)

assert len(report) == 2
assert report[0]["client"] == "Jose Lema"
assert report[1]["balance"] == 1525.0

print("\nALL VALIDATIONS SUCCESSFULL")


