"""Standard-library HTTP tests. Start Campusly first. Creates and removes only its own records."""
import json,sys,uuid,datetime,urllib.request,urllib.error,concurrent.futures,threading,os,http.cookiejar
BASE=sys.argv[1] if len(sys.argv)>1 else 'http://127.0.0.1:8080'
created=[];lock=threading.Lock();tag=uuid.uuid4().hex[:10]
cookies=http.cookiejar.CookieJar()
opener=urllib.request.build_opener(urllib.request.HTTPCookieProcessor(cookies))
def call(method,path,body=None,expected=200):
 data=json.dumps(body).encode() if body is not None else None
 req=urllib.request.Request(BASE+'/api'+path,data=data,method=method,headers={'Content-Type':'application/json','X-Campusly-Request':'true'})
 try:
  with opener.open(req,timeout=30) as r: status=r.status;raw=r.read()
 except urllib.error.HTTPError as e:status=e.code;raw=e.read()
 assert status==expected,(method,path,status,expected,raw.decode())
 return json.loads(raw) if raw else None
def add(module,body):
 record=call('POST','/'+module,body,201)
 with lock:created.append((module,record['id']))
 return record
try:
 email=os.environ.get('CAMPUSLY_ADMIN_EMAIL')
 password=os.environ.get('CAMPUSLY_TEST_ADMIN_PASSWORD')
 if not email or not password:
  raise SystemExit('Set CAMPUSLY_ADMIN_EMAIL and CAMPUSLY_TEST_ADMIN_PASSWORD to run authenticated HTTP checks. Use a test database.')
 call('POST','/auth/admin/login',dict(email=email,password=password))
 state=call('GET','/state');assert all(k in state for k in ['students','faculty','courses','resources','activities','bookings'])
 s=add('students',dict(name='HTTP Test '+tag,usn=tag,email=tag+'@example.com',department='CSE',year=2,status='Active'))
 assert any(x['id']==s['id'] for x in call('GET','/students?q='+tag))
 s['year']=3;call('PUT','/students/'+s['id'],s);assert call('GET','/students/'+s['id'])['year']==3
 call('POST','/students',s,409)
 f=add('faculty',dict(name='HTTP Teacher '+tag,email='teacher'+tag+'@example.com',department='CSE',designation='Professor',status='Active'))
 c=add('courses',dict(title='HTTP Course',code=tag,department='CSE',facultyId=f['id'],semester=3,credits=4,seats=30,enrolled=20))
 call('DELETE','/faculty/'+f['id'],expected=409)
 r=add('resources',dict(name='HTTP Lab '+tag,type='Lab',building='Block A',capacity=20,status='Available'))
 add('activities',dict(title='HTTP Event '+tag,category='Technical',date=datetime.date.today().isoformat(),venue='HTTP Lab',organizer='Test Club',status='Upcoming'))
 day=(datetime.date.today()+datetime.timedelta(days=2)).isoformat()
 body=dict(resourceId=r['id'],date=day,start=9,end=11,purpose='HTTP race '+tag,bookedBy='Test')
 def race(_):
  try:return add('bookings',body)['id']
  except AssertionError as e:
   if e.args[0][2]==409:return None
   raise
 with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:results=list(pool.map(race,range(8)))
 assert sum(x is not None for x in results)==1,results
 add('bookings',{**body,'start':11,'end':12})
 assert isinstance(call('GET','/export')['students'],list)
 print('PASS: all six modules, CRUD/search, protected FK, eight HTTP booking requests with one winner, adjacent booking and export')
finally:
 for module,id in reversed(created):
  try:call('DELETE','/'+module+'/'+id,expected=204)
  except Exception as e:print('Cleanup needed:',module,id,str(e),file=sys.stderr)
