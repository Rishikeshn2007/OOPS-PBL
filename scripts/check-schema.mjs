import { DatabaseSync } from 'node:sqlite'
import { readFileSync } from 'node:fs'
const db = new DatabaseSync(':memory:')
db.exec('PRAGMA foreign_keys=ON')
const statements = readFileSync(new URL('../backend/src/main/resources/schema.sql', import.meta.url), 'utf8').split('@@').filter(s => s.trim())
for (const s of statements) db.exec(s)
db.exec("INSERT INTO user_accounts(uid,email,name,status,createdAt) VALUES('u','u@gmail.com','User','PENDING','now')")
for (const s of statements) db.exec(s)
if (db.prepare('SELECT status FROM user_accounts').get().status !== 'PENDING') throw Error('Schema reinitialization lost account')
let rejected = false
try { db.exec("UPDATE user_accounts SET status='INVALID'") } catch { rejected = true }
if (!rejected) throw Error('Invalid approval status accepted')
db.exec("INSERT INTO resources(id,name,type,building,capacity,status) VALUES('r','Room','Classroom','A',20,'Available')")
db.exec("INSERT INTO resource_requests(id,userId,email,resourceId,date,start,end,purpose,status,createdAt) VALUES('q','u','u@gmail.com','r','2099-01-01',9,11,'Study','PENDING','now')")
rejected = false
try { db.exec("DELETE FROM resources WHERE id='r'") } catch { rejected = true }
if (!rejected) throw Error('Historical request resource reference lost')
rejected = false
try { db.exec("UPDATE resource_requests SET userId='nonexistent'") } catch { rejected = true }
if (!rejected) throw Error('Invalid owner accepted')
db.close()
console.log('PASS: schema reinitialization preserves accounts, approval status constraint, resource reference and owner foreign key')

