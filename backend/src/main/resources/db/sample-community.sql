INSERT INTO home_announcements (id,category,title,summary,details,posted_on,is_sample)
SELECT 1,'Public notice','Barangay Clean-Up Drive','Join us this Saturday at 7:00 AM for our community clean-up.',
       'Meet at Barangay Hall. Bring drinking water and gloves.',date('now','+8 hours'),1
WHERE NOT EXISTS (SELECT 1 FROM home_announcements WHERE id=1);
INSERT INTO home_announcements (id,category,title,summary,details,posted_on,is_sample)
SELECT 2,'SK update','SK General Assembly','Meet the SK officers at Barangay Hall.',
       'Residents are welcome to share ideas for youth activities.',date('now','+8 hours','-1 day'),1
WHERE NOT EXISTS (SELECT 1 FROM home_announcements WHERE id=2);
INSERT OR IGNORE INTO community_posts(id,publisher_id,kind,title,details,location,starts_at,ends_at,sample_art)
VALUES (-1,5,'ACTIVITY','SK General Assembly','Meet your SK officers and discuss upcoming youth activities.','Barangay Hall',
        strftime('%Y-%m-%dT09:00','now','+8 hours','+1 day'),strftime('%Y-%m-%dT12:00','now','+8 hours','+1 day'),'assembly'),
       (-2,5,'ACTIVITY','SK Volleyball Tournament','Join the community volleyball tournament.','Barangay Court',
        strftime('%Y-%m-%dT08:00','now','+8 hours','+2 days'),strftime('%Y-%m-%dT17:00','now','+8 hours','+2 days'),'volleyball');
INSERT OR IGNORE INTO community_posts(id,publisher_id,kind,title,details,location,ends_at,sample_art)
VALUES (-3,4,'JOB','Service Crew','Department of Labor and Employment','Various locations',strftime('%Y-%m-%dT23:59','now','+8 hours','+30 days'),'dole'),
       (-4,4,'JOB','Sales Associate','SM Supermalls','SM Lipa, Batangas',strftime('%Y-%m-%dT23:59','now','+8 hours','+30 days'),'sm'),
       (-5,4,'JOB','School Staff','Department of Education','Batangas',strftime('%Y-%m-%dT23:59','now','+8 hours','+30 days'),'deped');
