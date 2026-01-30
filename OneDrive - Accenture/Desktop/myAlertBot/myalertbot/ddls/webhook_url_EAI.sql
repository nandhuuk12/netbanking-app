INSERT INTO `myalertbot`.`assignment_group_mapping` (`Queue_name`, `sys_id`, `app_grp`) VALUES ('DIA APAC AI BizTalk Team', '5c7ff4064fa9eb40986149401310c7b11', 'ESS-EAI & Emerging Tech');

update assignment_group_mapping set teams_channel='https://accenture.webhook.office.com/webhookb2/3eb9cb48-d2d8-454e-87ab-5e63377fbdd4@e0793d39-0939-496d-b129-198edd916feb/IncomingWebhook/e578d64b3b6d4ac79c9e886026cd12e0/365a0d17-fa41-48c3-a1dc-f67585aa0b52' where Queue_name in ('DIA BizTalk Team','DIA BizTalk 1st Lvl Team','DIA BizTalk Deployment Team','DIA APAC AI BizTalk Team');

update assignment_group_mapping set teams_channel='https://accenture.webhook.office.com/webhookb2/d6a5220e-9562-4fb6-9db0-8825d8ed2ee3@e0793d39-0939-496d-b129-198edd916feb/IncomingWebhook/f0c79aec992244ab9659a95c439306a8/365a0d17-fa41-48c3-a1dc-f67585aa0b52' where Queue_name in ('DIA SAP CPI Team','DIA SAP PI Team');

update assignment_group_mapping set teams_channel='https://accenture.webhook.office.com/webhookb2/74f2af4f-63f9-45ac-be29-85560300de75@e0793d39-0939-496d-b129-198edd916feb/IncomingWebhook/96e334fe24d243b481ffb931e77d4cbc/365a0d17-fa41-48c3-a1dc-f67585aa0b52' where Queue_name in ('DIA MuleSoft Deployment Team','DIA MuleSoft and API Support Team');

update assignment_group_mapping set teams_channel='https://accenture.webhook.office.com/webhookb2/914c087a-260c-4429-a8e1-7de40e824ae9@e0793d39-0939-496d-b129-198edd916feb/IncomingWebhook/ac9a9cc830724d2a87d5613c0cb2bb5e/365a0d17-fa41-48c3-a1dc-f67585aa0b52' where Queue_name in ('DIA Rotkreuz WebApps Team - Solution Maintenance','DIA Global .NET Application Hosting Team');

update assignment_group_mapping set teams_channel='https://accenture.webhook.office.com/webhookb2/1710e23c-8f12-491e-9c1c-06d316477535@e0793d39-0939-496d-b129-198edd916feb/IncomingWebhook/afbce58058c64e3ba09e71cc5604cc9a/365a0d17-fa41-48c3-a1dc-f67585aa0b52' where Queue_name = 'DIA Rotkreuz ESX Support Team';
